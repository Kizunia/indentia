package com.indentia.backend.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The one exception services throw to signal an expected failure (ADR 0009).
 *
 * <p>The {@link ErrorCode} decides status, title and the message the user sees. {@code fieldErrors} (optional)
 * map a request path such as {@code items.0.requiredQuantity} to a field message. The exception's own
 * {@link #getMessage()} is for the log only and is never sent to the client.
 */
public class AppException extends RuntimeException {

    private final ErrorCode code;
    private final Map<String, String> fieldErrors;

    public AppException(ErrorCode code) {
        this(code, Map.of(), null);
    }

    public AppException(ErrorCode code, Map<String, String> fieldErrors) {
        this(code, fieldErrors, null);
    }

    /** @param logMessage diagnostic text for the log; never shown to the user */
    protected AppException(ErrorCode code, Map<String, String> fieldErrors, String logMessage) {
        super(logMessage != null ? logMessage : code.name());
        this.code = code;
        this.fieldErrors = Map.copyOf(new LinkedHashMap<>(fieldErrors));
    }

    /** A {@code VALIDATION_FAILED} error for one field. */
    public static AppException validation(String field, String message) {
        return new AppException(ErrorCode.VALIDATION_FAILED, Map.of(field, message));
    }

    public ErrorCode code() {
        return code;
    }

    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }
}
