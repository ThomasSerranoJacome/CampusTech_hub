package com.campustech.hub.service;

import com.campustech.hub.dto.LoginRequest;
import com.campustech.hub.dto.LoginResponse;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
public class AuthService {
    private static final String INVALID_CREDENTIALS = "Invalid email or password.";

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long expirationMillis;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       JwtEncoder jwtEncoder,
                       @Value("${spring.application.name}") String issuer,
                       @Value("${app.jwt.expiration-ms}") long expirationMillis) {
        if (expirationMillis <= 0) {
            throw new IllegalArgumentException("JWT expiration must be positive.");
        }
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.expirationMillis = expirationMillis;
    }

    public LoginResponse login(LoginRequest request) {
        // BCrypt solo usa los primeros 72 bytes de la contraseña.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        // El AuthenticationManager delega en el AuthenticationProvider (DaoAuthenticationProvider),
        // que busca el usuario con el UserDetailsService y compara la contraseña con BCrypt.
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        } catch (AuthenticationException exception) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException(INVALID_CREDENTIALS));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusMillis(expirationMillis))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(token, "Bearer", user.getEmail(), user.getName(), user.getRole());
    }
}
