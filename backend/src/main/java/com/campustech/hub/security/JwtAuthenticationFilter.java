package com.campustech.hub.security;

import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final DefaultBearerTokenResolver tokenResolver = new DefaultBearerTokenResolver();
    private final JwtDecoder jwtDecoder;
    private final UserRepository userRepository;
    private final AuthenticationEntryPoint entryPoint;

    public JwtAuthenticationFilter(JwtDecoder jwtDecoder, UserRepository userRepository,
                                   AuthenticationEntryPoint entryPoint) {
        this.jwtDecoder = jwtDecoder;
        this.userRepository = userRepository;
        this.entryPoint = entryPoint;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "POST".equals(request.getMethod()) && "/api/auth/login".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token;
        try {
            token = tokenResolver.resolve(request);
        } catch (OAuth2AuthenticationException exception) {
            entryPoint.commence(request, response, exception);
            return;
        }

        if (token != null) {
            try {
                String subject = jwtDecoder.decode(token).getSubject();
                User user = userRepository.findById(Long.valueOf(subject))
                        .orElseThrow(() -> new InvalidBearerTokenException("Invalid token account."));
                var authentication = UsernamePasswordAuthenticationToken.authenticated(user.getEmail(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            } catch (JwtException | IllegalArgumentException | InvalidBearerTokenException exception) {
                entryPoint.commence(request, response, new InvalidBearerTokenException("Invalid or expired token."));
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
