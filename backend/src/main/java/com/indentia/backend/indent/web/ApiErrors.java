package com.indentia.backend.indent.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.http.ProblemDetail;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * The error responses every secured endpoint can return, documented once. All of them are the same ProblemDetail
 * with a stable {@code code} (docs/technical/api/error-handling.md).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@ApiResponse(
        responseCode = "400",
        description = "VALIDATION_FAILED or INDENT_EMPTY: see fieldErrors",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(
        responseCode = "401",
        description = "UNAUTHENTICATED: missing or invalid token",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(
        responseCode = "403",
        description = "FORBIDDEN: the role may not do this",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(
        responseCode = "404",
        description = "NOT_FOUND: missing, or outside the user's scope",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(
        responseCode = "409",
        description = "DUPLICATE_ITEM, NOT_EDITABLE or VERSION_CONFLICT",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@interface ApiErrors {}
