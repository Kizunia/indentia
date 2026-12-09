package com.indentia.backend.common.exception;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pins the error catalogue to docs/plan/contracts/errors.md. The expected values are written out here on
 * purpose, independently of the enum, so an accidental change to a status or a user-facing text fails.
 */
class ErrorCodeTest {

    private record Expected(HttpStatus status, String title, String message) {}

    private static final Map<ErrorCode, Expected> CONTRACT = Map.ofEntries(
            Map.entry(
                    ErrorCode.UNAUTHENTICATED,
                    new Expected(
                            HttpStatus.UNAUTHORIZED,
                            "Not signed in",
                            "You are not signed in. Please sign in and try again.")),
            Map.entry(
                    ErrorCode.FORBIDDEN,
                    new Expected(HttpStatus.FORBIDDEN, "Not allowed", "You do not have permission to do this.")),
            Map.entry(
                    ErrorCode.NOT_FOUND,
                    new Expected(HttpStatus.NOT_FOUND, "Not found", "We could not find what you were looking for.")),
            Map.entry(
                    ErrorCode.VALIDATION_FAILED,
                    new Expected(
                            HttpStatus.BAD_REQUEST, "Please check the form", "Please correct the highlighted fields.")),
            Map.entry(
                    ErrorCode.INDENT_EMPTY,
                    new Expected(
                            HttpStatus.BAD_REQUEST,
                            "Add an item first",
                            "An Indent cannot be saved without at least one Item.")),
            Map.entry(
                    ErrorCode.DUPLICATE_ITEM,
                    new Expected(
                            HttpStatus.CONFLICT,
                            "Item already added",
                            "This item is already in the indent. Edit its quantity instead.")),
            Map.entry(
                    ErrorCode.NOT_EDITABLE,
                    new Expected(
                            HttpStatus.CONFLICT,
                            "Indent cannot be changed",
                            "This indent can no longer be changed because it is not a Draft.")),
            Map.entry(
                    ErrorCode.VERSION_CONFLICT,
                    new Expected(
                            HttpStatus.CONFLICT,
                            "Indent was changed",
                            "This indent was changed by someone else. Reload to see the latest version.")),
            Map.entry(
                    ErrorCode.STOCK_UNAVAILABLE,
                    new Expected(
                            HttpStatus.BAD_GATEWAY,
                            "Stock unavailable",
                            "Current stock could not be retrieved right now. Please try again.")),
            Map.entry(
                    ErrorCode.EXPORT_FAILED,
                    new Expected(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Export failed",
                            "The export could not be completed. Please try again.")),
            Map.entry(
                    ErrorCode.INTERNAL,
                    new Expected(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Something went wrong",
                            "Something went wrong. Please try again.")));

    @Test
    void theCatalogueHasExactlyTheElevenContractCodes() {
        assertThat(ErrorCode.values()).containsExactlyInAnyOrderElementsOf(CONTRACT.keySet());
    }

    @Test
    void everyCodeMatchesTheContract() {
        CONTRACT.forEach((code, expected) -> {
            assertThat(code.status()).as("%s status", code).isEqualTo(expected.status());
            assertThat(code.title()).as("%s title", code).isEqualTo(expected.title());
            assertThat(code.message()).as("%s message", code).isEqualTo(expected.message());
        });
    }

    @Test
    void appExceptionKeepsItsLogMessageOutOfTheCodeText() {
        AppException ex =
                new AppException(ErrorCode.VALIDATION_FAILED, java.util.Map.of(), "SELECT secret FROM somewhere");

        assertThat(ex.code()).isEqualTo(ErrorCode.VALIDATION_FAILED);
        assertThat(ex.code().message()).doesNotContain("SELECT");
        assertThat(ex.getMessage()).contains("SELECT"); // kept for the log only
    }

    @Test
    void validationHelperBuildsASingleFieldError() {
        AppException ex = AppException.validation("requiredDate", "Required date cannot be before the indent date.");

        assertThat(ex.code()).isEqualTo(ErrorCode.VALIDATION_FAILED);
        assertThat(ex.fieldErrors())
                .containsExactly(Map.entry("requiredDate", "Required date cannot be before the indent date."));
    }
}
