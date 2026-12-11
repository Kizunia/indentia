package com.indentia.backend.common.validation;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.stereotype.Component;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;

/**
 * Runs Bean Validation on a request object from the service layer, so a rule holds for every caller (controller,
 * test, job), not only for requests that came through a controller with {@code @Valid}.
 *
 * <p>Failures become {@code VALIDATION_FAILED} with one entry per field, keyed by the request path
 * ({@code items.0.requiredQuantity}, the same form the error handler uses).
 */
@Component
public class BeanValidator {

    private final Validator validator;

    public BeanValidator(Validator validator) {
        this.validator = validator;
    }

    /** @throws AppException {@code VALIDATION_FAILED} listing every violated field */
    public void validate(Object request) {
        Set<ConstraintViolation<Object>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return;
        }
        Map<String, String> errors = new LinkedHashMap<>();
        violations.stream()
                .sorted((a, b) -> a.getPropertyPath()
                        .toString()
                        .compareTo(b.getPropertyPath().toString()))
                .forEach(v -> errors.putIfAbsent(path(v), v.getMessage()));
        throw new AppException(ErrorCode.VALIDATION_FAILED, errors);
    }

    private static String path(ConstraintViolation<?> violation) {
        return violation.getPropertyPath().toString().replaceAll("\\[(\\d+)]", ".$1");
    }
}
