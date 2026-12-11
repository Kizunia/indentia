package com.indentia.backend.common.error;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

/**
 * Turns every failure into the single error body of {@link ProblemDetails} (ADR 0009, FR-22, rule R11).
 *
 * <ul>
 *   <li>{@link AppException}: the code it carries.
 *   <li>Bean validation, unreadable or unknown-field JSON, bad query parameters: {@code VALIDATION_FAILED}
 *       with {@code fieldErrors}.
 *   <li>Spring Security 401 / 403: {@code UNAUTHENTICATED} / {@code FORBIDDEN}.
 *   <li>Anything else: {@code INTERNAL}. The stack trace is logged with the request id and never returned.
 * </ul>
 *
 * Extends {@link ResponseEntityExceptionHandler} so that every Spring MVC exception also ends up in the same
 * shape (see {@link #handleExceptionInternal}).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    ResponseEntity<Object> handleApp(AppException ex, HttpServletRequest request) {
        log.info("Request failed with {}: {}", ex.code(), ex.getMessage());
        return respond(ex.code(), ex.fieldErrors(), request.getRequestURI(), null);
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<Object> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        log.debug("Authentication failed: {}", ex.getMessage());
        return respond(ErrorCode.UNAUTHENTICATED, Map.of(), request.getRequestURI(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.debug("Access denied: {}", ex.getMessage());
        return respond(ErrorCode.FORBIDDEN, Map.of(), request.getRequestURI(), null);
    }

    /** Constraint annotations on non-body parameters of older code paths ({@code @Validated} classes). */
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            fieldErrors.put(lastSegment(violation.getPropertyPath().toString()), violation.getMessage());
        }
        return respond(ErrorCode.VALIDATION_FAILED, fieldErrors, request.getRequestURI(), null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(ErrorCode.INTERNAL, Map.of(), request.getRequestURI(), null);
    }

    // ---- Spring MVC exceptions: same body, with field errors where the framework knows them ----

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(normalizePath(error.getField()), messageOf(error));
        }
        for (ObjectError error : ex.getBindingResult().getGlobalErrors()) {
            fieldErrors.putIfAbsent(error.getObjectName(), messageOf(error));
        }
        return respond(ErrorCode.VALIDATION_FAILED, fieldErrors, instance(request), headers);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = result.getMethodParameter().getParameterName();
            String key = name != null ? name : "request";
            result.getResolvableErrors()
                    .forEach(error -> fieldErrors.putIfAbsent(key, messageOf(error.getDefaultMessage())));
        });
        return respond(ErrorCode.VALIDATION_FAILED, fieldErrors, instance(request), headers);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        if (ex.getCause() instanceof JacksonException jackson) {
            String path = pathOf(jackson);
            if (!path.isEmpty()) {
                boolean unknown = jackson instanceof UnrecognizedPropertyException;
                fieldErrors.put(path, unknown ? "This field is not allowed." : "Invalid value.");
            }
        }
        log.debug("Unreadable request body: {}", ex.getMessage());
        return respond(ErrorCode.VALIDATION_FAILED, fieldErrors, instance(request), headers);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        return respond(
                ErrorCode.VALIDATION_FAILED,
                Map.of(ex.getParameterName(), "This parameter is required."),
                instance(request),
                headers);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String name = ex.getPropertyName() != null ? ex.getPropertyName() : "request";
        return respond(ErrorCode.VALIDATION_FAILED, Map.of(name, "Invalid value."), instance(request), headers);
    }

    /**
     * Every other Spring MVC exception (unknown route, wrong method, unsupported media type, ...) lands here.
     * The catalogue is closed, so the HTTP status picks the code: 404 and 405 are {@code NOT_FOUND}, other 4xx
     * are {@code VALIDATION_FAILED}, 5xx are {@code INTERNAL}.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        ErrorCode code = codeFor(statusCode);
        if (statusCode.is5xxServerError()) {
            log.error("Server error on {}", instance(request), ex);
        }
        return respond(code, Map.of(), instance(request), headers);
    }

    // ---- helpers ----

    private static ResponseEntity<Object> respond(
            ErrorCode code, Map<String, String> fieldErrors, String instance, @Nullable HttpHeaders headers) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(code.status());
        if (headers != null) {
            builder.headers(headers);
        }
        return builder.body(ProblemDetails.of(code, fieldErrors, instance));
    }

    private static ErrorCode codeFor(HttpStatusCode status) {
        int value = status.value();
        if (value == 401) {
            return ErrorCode.UNAUTHENTICATED;
        }
        if (value == 403) {
            return ErrorCode.FORBIDDEN;
        }
        if (value == 404 || value == 405) {
            return ErrorCode.NOT_FOUND;
        }
        return status.is4xxClientError() ? ErrorCode.VALIDATION_FAILED : ErrorCode.INTERNAL;
    }

    private static String instance(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }

    /** {@code items[0].requiredQuantity} becomes {@code items.0.requiredQuantity} (the contract's key format). */
    static String normalizePath(String path) {
        return path.replaceAll("\\[(\\d+)]", ".$1");
    }

    private static String lastSegment(String path) {
        int dot = path.lastIndexOf('.');
        return dot < 0 ? path : path.substring(dot + 1);
    }

    private static String messageOf(org.springframework.context.MessageSourceResolvable error) {
        return messageOf(error.getDefaultMessage());
    }

    private static String messageOf(@Nullable String message) {
        return message != null ? message : "Invalid value.";
    }

    private static String pathOf(JacksonException ex) {
        List<JacksonException.Reference> path = ex.getPath();
        StringBuilder joined = new StringBuilder();
        for (JacksonException.Reference reference : path) {
            String segment = reference.getPropertyName() != null
                    ? reference.getPropertyName()
                    : String.valueOf(reference.getIndex());
            if (joined.length() > 0) {
                joined.append('.');
            }
            joined.append(segment);
        }
        return joined.toString();
    }
}
