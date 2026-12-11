package com.indentia.backend.common.error;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

/** The parts of the handler that integration tests cannot reach: unexpected failures and path formatting. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void anUnexpectedExceptionNeverLeaksItsMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/indents");

        ResponseEntity<Object> response = handler.handleUnexpected(
                new IllegalStateException("could not execute SELECT * FROM users WHERE password = 'x'"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        ProblemDetail body = (ProblemDetail) response.getBody();
        assertThat(body.getDetail()).isEqualTo("Something went wrong. Please try again.");
        assertThat(body.getTitle()).isEqualTo("Something went wrong");
        assertThat(body.getProperties()).containsEntry("code", "INTERNAL");
        assertThat(body.toString()).doesNotContain("SELECT").doesNotContain("password");
        assertThat(body.getInstance()).hasToString("/api/indents");
    }

    @Test
    void indexedPathsUseTheContractsDotFormat() {
        assertThat(GlobalExceptionHandler.normalizePath("items[0].requiredQuantity"))
                .isEqualTo("items.0.requiredQuantity");
        assertThat(GlobalExceptionHandler.normalizePath("items[12].tags[3]")).isEqualTo("items.12.tags.3");
        assertThat(GlobalExceptionHandler.normalizePath("requiredDate")).isEqualTo("requiredDate");
    }

    @Test
    void theProblemBodyOmitsEmptyFieldErrors() {
        ProblemDetail withoutFields =
                ProblemDetails.of(com.indentia.backend.common.exception.ErrorCode.NOT_FOUND, Map.of(), "/x");
        ProblemDetail withFields = ProblemDetails.of(
                com.indentia.backend.common.exception.ErrorCode.VALIDATION_FAILED, Map.of("a", "b"), "/x");

        assertThat(withoutFields.getProperties()).doesNotContainKey("fieldErrors");
        assertThat(withFields.getProperties()).containsKey("fieldErrors");
    }
}
