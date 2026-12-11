package com.indentia.backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * The closed catalogue of error codes the API can return (docs/plan/contracts/errors.md, ADR 0009).
 *
 * <p>Each code fixes the HTTP status, the heading a client shows ({@link #title()}) and the plain-language
 * message ({@link #message()}). The texts are the prototype's, verbatim: they are what the user reads, so
 * change them only together with the contract.
 */
public enum ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Not signed in", "You are not signed in. Please sign in and try again."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Not allowed", "You do not have permission to do this."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Not found", "We could not find what you were looking for."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Please check the form", "Please correct the highlighted fields."),
    INDENT_EMPTY(HttpStatus.BAD_REQUEST, "Add an item first", "An Indent cannot be saved without at least one Item."),
    DUPLICATE_ITEM(
            HttpStatus.CONFLICT,
            "Item already added",
            "This item is already in the indent. Edit its quantity instead."),
    NOT_EDITABLE(
            HttpStatus.CONFLICT,
            "Indent cannot be changed",
            "This indent can no longer be changed because it is not a Draft."),
    VERSION_CONFLICT(
            HttpStatus.CONFLICT,
            "Indent was changed",
            "This indent was changed by someone else. Reload to see the latest version."),
    STOCK_UNAVAILABLE(
            HttpStatus.BAD_GATEWAY,
            "Stock unavailable",
            "Current stock could not be retrieved right now. Please try again."),
    EXPORT_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR, "Export failed", "The export could not be completed. Please try again."),
    INTERNAL(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", "Something went wrong. Please try again.");

    private final HttpStatus status;
    private final String title;
    private final String message;

    ErrorCode(HttpStatus status, String title, String message) {
        this.status = status;
        this.title = title;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    /** Short heading for an error dialog. */
    public String title() {
        return title;
    }

    /** The user-facing message, sent as the ProblemDetail {@code detail}. */
    public String message() {
        return message;
    }
}
