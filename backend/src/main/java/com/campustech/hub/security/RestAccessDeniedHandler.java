package com.campustech.hub.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 Forbidden: el usuario sí inició sesión pero su rol no le permite la acción
 * (por ejemplo, un USER intentando crear un taller o un usuario).
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {
    static final String ACCESS_DENIED_MESSAGE = "Access denied";

    private final SecurityErrorResponseWriter errorWriter;

    public RestAccessDeniedHandler(SecurityErrorResponseWriter errorWriter) {
        this.errorWriter = errorWriter;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException {
        errorWriter.write(request, response, HttpStatus.FORBIDDEN, ACCESS_DENIED_MESSAGE);
    }
}
