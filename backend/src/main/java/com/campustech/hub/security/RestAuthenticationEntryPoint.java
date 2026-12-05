package com.campustech.hub.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 401 Unauthorized: la petición no trae token, o el token es inválido / expiró.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    static final String MISSING_TOKEN_MESSAGE = "Authentication is required to access this resource";
    static final String INVALID_TOKEN_MESSAGE = "Invalid or expired token";

    private final SecurityErrorResponseWriter errorWriter;

    public RestAuthenticationEntryPoint(SecurityErrorResponseWriter errorWriter) {
        this.errorWriter = errorWriter;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException {
        boolean invalidToken = exception instanceof OAuth2AuthenticationException;
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE,
                invalidToken ? "Bearer error=\"invalid_token\"" : "Bearer");
        errorWriter.write(request, response, HttpStatus.UNAUTHORIZED,
                invalidToken ? INVALID_TOKEN_MESSAGE : MISSING_TOKEN_MESSAGE);
    }
}
