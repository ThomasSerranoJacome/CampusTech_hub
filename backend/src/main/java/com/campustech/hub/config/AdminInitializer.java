package com.campustech.hub.config;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.model.Role;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.service.UserService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AdminInitializer {
    @Bean
    ApplicationRunner initializeAdmin(UserRepository userRepository, UserService userService, Validator validator,
                                      @Value("${app.admin.username}") String name,
                                      @Value("${app.admin.email}") String email,
                                      @Value("${app.admin.password}") String password) {
        return args -> {
            if (userRepository.existsByRole(Role.ADMIN)) {
                return;
            }

            CreateUserRequest request = new CreateUserRequest(name, email, password, Role.ADMIN);
            if (!validator.validate(request).isEmpty()) {
                throw new IllegalStateException("Set valid CAMPUS_ADMIN_NAME, CAMPUS_ADMIN_EMAIL and "
                        + "CAMPUS_ADMIN_PASSWORD values to create the initial administrator.");
            }
            try {
                userService.create(request);
            } catch (BusinessRuleException exception) {
                if (!userRepository.existsByRole(Role.ADMIN)) {
                    throw exception;
                }
            }
        };
    }
}
