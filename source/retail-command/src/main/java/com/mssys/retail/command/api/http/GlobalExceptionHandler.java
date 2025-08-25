package com.mssys.retail.command.api.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mssys.retail.command.application.CommandBusinessException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @Value("${app.errors.include-stacktrace:false}")
    private boolean includeStacktrace;

    public record Violation(String field, String message, Object rejectedValue) {}

    public record ApiError(
            OffsetDateTime timestamp,
            int status,
            String error,
            String code,
            String message,
            String path,
            String method,
            String traceId,
            List<Violation> violations,
            String stackTrace
    ) {}

    private ResponseEntity<ApiError> build(HttpStatus status,
                                           String code,
                                           String message,
                                           HttpServletRequest req,
                                           List<Violation> violations,
                                           Throwable ex) {
        String stack = null;
        if (includeStacktrace && ex != null) {
            stack = stackToString(ex);
        }
        ApiError body = new ApiError(
                OffsetDateTime.now(ZoneOffset.UTC),
                status.value(),
                status.getReasonPhrase(),
                code,
                (StringUtils.hasText(message) ? message : status.getReasonPhrase()),
                req != null ? req.getRequestURI() : null,
                req != null ? req.getMethod() : null,
                currentTraceId(),
                (violations == null || violations.isEmpty()) ? null : violations,
                stack
        );
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    private static String stackToString(Throwable ex) {
        var sb = new StringBuilder(2048);
        sb.append(ex.toString()).append('\n');
        for (StackTraceElement el : ex.getStackTrace()) sb.append("\tat ").append(el).append('\n');
        Throwable cause = ex.getCause();
        while (cause != null && cause != ex) {
            sb.append("Caused by: ").append(cause).append('\n');
            for (StackTraceElement el : cause.getStackTrace()) sb.append("\tat ").append(el).append('\n');
            cause = cause.getCause();
        }
        return sb.toString();
    }

    private String currentTraceId() {
        return null;
    }

    private static List<Violation> fromFieldErrors(org.springframework.validation.Errors errors) {
        if (errors == null) return List.of();
        return errors.getFieldErrors().stream()
                .map(fe -> new Violation(fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()))
                .collect(Collectors.toList());
    }

    private static List<Violation> fromConstraintViolations(Set<ConstraintViolation<?>> cvs) {
        if (cvs == null || cvs.isEmpty()) return List.of();
        return cvs.stream()
                .map(cv -> new Violation(
                        String.valueOf(cv.getPropertyPath()),
                        cv.getMessage(),
                        cv.getInvalidValue()))
                .collect(Collectors.toList());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var violations = fromFieldErrors(ex.getBindingResult());
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Validation failed", req, violations, ex);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiError> handleBindException(BindException ex, HttpServletRequest req) {
        var violations = fromFieldErrors(ex);
        return build(HttpStatus.BAD_REQUEST, "BIND_ERROR", "Binding failed", req, violations, ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        var violations = fromConstraintViolations(ex.getConstraintViolations());
        return build(HttpStatus.BAD_REQUEST, "CONSTRAINT_VIOLATION", "Constraint violation", req, violations, ex);
    }

    @ExceptionHandler({ MissingServletRequestParameterException.class })
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        String msg = "Missing request parameter: " + ex.getParameterName();
        return build(HttpStatus.BAD_REQUEST, "MISSING_PARAMETER", msg, req, null, ex);
    }

    @ExceptionHandler({ MissingRequestHeaderException.class })
    public ResponseEntity<ApiError> handleMissingHeader(MissingRequestHeaderException ex, HttpServletRequest req) {
        String msg = "Missing request header: " + ex.getHeaderName();
        return build(HttpStatus.BAD_REQUEST, "MISSING_HEADER", msg, req, null, ex);
    }

    @ExceptionHandler({ MethodArgumentTypeMismatchException.class })
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String msg = "Type mismatch for parameter '" + ex.getName() + "'" +
                (ex.getRequiredType() != null ? ", expected: " + ex.getRequiredType().getSimpleName() : "");
        return build(HttpStatus.BAD_REQUEST, "TYPE_MISMATCH", msg, req, null, ex);
    }

    @ExceptionHandler({ ConversionFailedException.class })
    public ResponseEntity<ApiError> handleConversionFailed(ConversionFailedException ex, HttpServletRequest req) {
        String msg = "Failed to convert value: " + ex.getValue();
        return build(HttpStatus.BAD_REQUEST, "CONVERSION_FAILED", msg, req, null, ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", "Malformed JSON body", req, null, ex);
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ApiError> handleJsonProcessing(JsonProcessingException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "JSON_PROCESSING_ERROR", ex.getOriginalMessage(), req, null, ex);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> handleNoHandler(NoHandlerFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NO_HANDLER_FOUND", "No handler found for " + ex.getHttpMethod() + " " + ex.getRequestURL(), req, null, ex);
    }

    @ExceptionHandler({ EntityNotFoundException.class, NoSuchElementException.class })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.getSupportedHttpMethods() != null) headers.setAllow(ex.getSupportedHttpMethods());
        var resp = build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", ex.getMessage(), req, null, ex);
        return new ResponseEntity<>(resp.getBody(), headers, resp.getStatusCode());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_ACCEPTABLE, "NOT_ACCEPTABLE", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ApiError> handleMissingPathVariable(MissingPathVariableException ex, HttpServletRequest req) {
        String msg = "Missing path variable: " + ex.getVariableName();
        return build(HttpStatus.BAD_REQUEST, "MISSING_PATH_VARIABLE", msg, req, null, ex);
    }

    @ExceptionHandler({ DataIntegrityViolationException.class })
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "DATA_INTEGRITY_VIOLATION", rootMsg(ex), req, null, ex);
    }

    @ExceptionHandler({ DuplicateKeyException.class })
    public ResponseEntity<ApiError> handleDuplicateKey(DuplicateKeyException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "DUPLICATE_KEY", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler({ ObjectOptimisticLockingFailureException.class, OptimisticLockingFailureException.class })
    public ResponseEntity<ApiError> handleOptimisticLock(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "OPTIMISTIC_LOCK", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ApiError> handleTxSystem(TransactionSystemException ex, HttpServletRequest req) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "TRANSACTION_ERROR", rootMsg(ex), req, null, ex);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleIllegalState(IllegalStateException ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "ILLEGAL_STATE", ex.getMessage(), req, null, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", rootMsg(ex), req, null, ex);
    }

    @ExceptionHandler(CommandBusinessException.class)
    public ResponseEntity<ApiError> handleGeneric(CommandBusinessException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", rootMsg(ex), req, null, ex);
    }

    private static String rootMsg(Throwable ex) {
        Throwable t = ex;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() != null ? t.getMessage() : ex.getMessage();
    }
}
