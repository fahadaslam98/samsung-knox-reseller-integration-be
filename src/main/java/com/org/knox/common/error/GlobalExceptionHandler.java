package com.org.knox.common.error;

import com.org.knox.common.api.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler that converts all unhandled exceptions into a consistent ApiError response
 * so that the frontend always receives the same error structure.
 */
@RestControllerAdvice(basePackages = "com.org.knox")
public class GlobalExceptionHandler {

    private String extractPath(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : null;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.toList());
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "VALIDATION_ERROR", "Validation failed", details, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingServletRequestParameter(MissingServletRequestParameterException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "MISSING_PARAMETER", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.METHOD_NOT_ALLOWED.value(), "METHOD_NOT_ALLOWED", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), "UNSUPPORTED_MEDIA_TYPE", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.toList());
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "CONSTRAINT_VIOLATION", "Validation failed", details, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuth(AuthenticationException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.FORBIDDEN.value(), "FORBIDDEN", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxSize(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.PAYLOAD_TOO_LARGE.value(), "FILE_TOO_LARGE", "Uploaded file is too large", null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(body);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ApiError> handleIO(IOException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.BAD_REQUEST.value(), "IO_ERROR", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.BAD_REQUEST;
        ApiError body = ApiError.of(status.value(), ex.getReason() != null ? ex.getReason().toUpperCase().replace(' ', '_') : status.name(), ex.getReason(), null, extractPath(request), null);
        return ResponseEntity.status(status).body(body);
    }

    // Knox upstream error mappings
    @ExceptionHandler(com.org.knox.knox.exception.KnoxExceptions.KnoxUnauthorizedException.class)
    public ResponseEntity<ApiError> handleKnox401(com.org.knox.knox.exception.KnoxExceptions.KnoxUnauthorizedException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.UNAUTHORIZED.value(), "KNOX_UNAUTHORIZED", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(com.org.knox.knox.exception.KnoxExceptions.KnoxForbiddenException.class)
    public ResponseEntity<ApiError> handleKnox403(com.org.knox.knox.exception.KnoxExceptions.KnoxForbiddenException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(HttpStatus.FORBIDDEN.value(), "KNOX_FORBIDDEN", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(com.org.knox.knox.exception.KnoxExceptions.KnoxRateLimitException.class)
    public ResponseEntity<ApiError> handleKnox429(com.org.knox.knox.exception.KnoxExceptions.KnoxRateLimitException ex, HttpServletRequest request) {
        ApiError body = ApiError.of(429, "KNOX_RATE_LIMIT", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(429).header("Retry-After", String.valueOf(ex.getRetryAfterSeconds())).body(body);
    }

    @ExceptionHandler(com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException.class)
    public ResponseEntity<ApiError> handleKnoxUpstream(com.org.knox.knox.exception.KnoxExceptions.KnoxUpstreamException ex, HttpServletRequest request) {
        int status = ex.getStatus();
        if (status < 100) status = 500;
        ApiError body = ApiError.of(status, "KNOX_UPSTREAM", ex.getMessage(), null, extractPath(request), null);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex, HttpServletRequest request) {
        // Fallback handler for unexpected exceptions
        ApiError body = ApiError.of(HttpStatus.INTERNAL_SERVER_ERROR.value(), "INTERNAL_ERROR", "An unexpected error occurred", List.of(ex.getClass().getSimpleName()), extractPath(request), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
