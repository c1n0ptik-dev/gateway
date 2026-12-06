package com.darii.gateway.exception;

import java.net.SocketTimeoutException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.logging.Logger;

import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

import com.darii.gateway.model.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class ExceptionsHandler {
    private static final Logger logger = Logger.getLogger(ExceptionsHandler.class.getName());

    @ExceptionHandler(RouteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRouteNotFoundException(RouteNotFoundException ex,
            HttpServletRequest request) {
        return createResponseEntity(404, "Not Found", "No route configured for " + request
                .getRequestURI(), request.getRequestURI());
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleResourceAccessException(ResourceAccessException ex,
            HttpServletRequest request) {
        if (SocketTimeoutException.class.isInstance(ex)) {
            return createResponseEntity(502, "Timeout",
                    "Slow response",
                    request.getRequestURI());
        }

        return createResponseEntity(504, "Timeout", "Downstream unreachable or connection broken",
                request.getRequestURI());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex, HttpServletRequest request) {
        return createResponseEntity(500, "Invalid request", "Incorrect data input", request.getRequestURI());
    }

    @ExceptionHandler(EmailRegisteredException.class)
    public ResponseEntity<ErrorResponse> handeEmailRegisteredException(EmailRegisteredException ex,
            HttpServletRequest request) {
        return createResponseEntity(409, "Registration error", "Email " + ex.getMessage() + " is already registered",
                request.getRequestURI());
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTokenException(Exception ex, HttpServletRequest request) {
        logger.warning(ex.getMessage());
        return createResponseEntity(401, "Invalid token", "Token is not valid.", request.getRequestURI());
    }

    @ExceptionHandler(BadCredentialsExcepiton.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentialsException(Exception ex, HttpServletRequest request) {
        logger.warning(ex.getMessage());
        return createResponseEntity(401, "Invalid credentials", "Credentials are not valid " + ex.getMessage(),
                request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex, HttpServletRequest request) {
        logger.warning(ex.getMessage());
        return createResponseEntity(500, "Error", "Unhandled error occured", request.getRequestURI());
    }

    private ResponseEntity<ErrorResponse> createResponseEntity(Integer status, String error, String message,
            String path) {
        var errorResponse = new ErrorResponse(error, message, path, Timestamp.valueOf(LocalDateTime.now()));

        return ResponseEntity.status(status).body(errorResponse);
    }
}
