package com.indentia.backend.common.error;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;

import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.common.web.RequestIdFilter;

/**
 * Builds the one error body the API returns (ADR 0009):
 * {@code { type, title, status, detail, instance, code, fieldErrors?, requestId }}.
 *
 * <p>Kept separate from {@link GlobalExceptionHandler} so the body has a single definition, however the
 * error was raised.
 */
public final class ProblemDetails {

    private ProblemDetails() {}

    public static ProblemDetail of(ErrorCode code, Map<String, String> fieldErrors, String instance) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), code.message());
        problem.setTitle(code.title());
        problem.setProperty("code", code.name());
        if (fieldErrors != null && !fieldErrors.isEmpty()) {
            problem.setProperty("fieldErrors", new LinkedHashMap<>(fieldErrors));
        }
        String requestId = MDC.get(RequestIdFilter.MDC_KEY);
        if (requestId != null) {
            problem.setProperty("requestId", requestId);
        }
        setInstance(problem, instance);
        return problem;
    }

    private static void setInstance(ProblemDetail problem, String instance) {
        if (instance == null) {
            return;
        }
        try {
            problem.setInstance(URI.create(instance));
        } catch (IllegalArgumentException ex) {
            // A request path that is not a valid URI: the body is still useful without it.
        }
    }
}
