package com.campustech.hub.service;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse create(CreateUserRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        String name = request.name().strip();
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at most 72 bytes.");
        }
        if (userRepository.existsByEmailIgnoreCase(email) || userRepository.existsByUsername(name)) {
            throw new BusinessRuleException("Email or username already exists.");
        }

        User user = new User(name, email, passwordEncoder.encode(request.password()), request.role());
        try {
            User savedUser = userRepository.saveAndFlush(user);
            return new UserResponse(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(),
                    savedUser.getRole());
        } catch (DataIntegrityViolationException exception) {
            if (userRepository.existsByEmailIgnoreCase(email) || userRepository.existsByUsername(name)) {
                throw new BusinessRuleException("Email or username already exists.");
            }
            throw exception;
        }
    }
}
