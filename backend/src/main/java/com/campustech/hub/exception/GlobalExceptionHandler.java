package com.campustech.hub.exception;

import com.campustech.hub.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatusException(ResponseStatusException exception, HttpServletRequest request){
        return buildErrorResponse(exception.getStatusCode(), exception.getReason(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException exception, HttpServletRequest request){
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();

        List<String> messages = new ArrayList<>();

        for (FieldError fieldError : fieldErrors) {
            String detail = fieldError.getField() + ": " + fieldError.getDefaultMessage();
            messages.add(detail);
        }

        String message = String.join(", ", messages);  //este .join es un metodo para que unamos varios textos.
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableRequest(HttpServletRequest request){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request body", request.getRequestURI());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException exception, HttpServletRequest request){
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessRule(BusinessRuleException exception, HttpServletRequest request){
        return buildErrorResponse(	HttpStatus.CONFLICT, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidParameter(MethodArgumentTypeMismatchException exception, HttpServletRequest request){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + exception.getName(), request.getRequestURI());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(HttpServletRequest request){
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid email or password", request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(HttpServletRequest request){
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Access denied", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception exception, HttpServletRequest request){

        if (exception instanceof ErrorResponse springError){
            ResponseEntity<ApiErrorResponse> response = buildErrorResponse(
                    springError.getStatusCode(),
                    "Request could not be processed",
                    request.getRequestURI()
            );

            return ResponseEntity.status(response.getStatusCode())
                    .headers(springError.getHeaders())
                    .body(response.getBody());
        }
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR ,"An unexpected error occurred",  request.getRequestURI());
    }


    private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatusCode statusCode, String message, String path){
        HttpStatus standardStatus = HttpStatus.resolve(statusCode.value());

        String error = "HTTP " + statusCode.value();

        if (standardStatus != null) {
            error = standardStatus.getReasonPhrase();
        }

        ApiErrorResponse response = new ApiErrorResponse(
                Instant.now(), statusCode.value(), error, message, path
        );

        return ResponseEntity.status(statusCode).body(response);

    }



}
