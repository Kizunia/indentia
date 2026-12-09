package com.indentia.backend.auth.dev;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.indentia.backend.auth.dev.dto.DevSessionRequest;
import com.indentia.backend.auth.dev.dto.DevSessionResponse;
import com.indentia.backend.auth.dto.TokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Dev-only sign-in switcher. Public on purpose (a developer has no session yet), which is why the whole
 * controller is limited to the {@code dev} and {@code test} profiles: under {@code prod} it does not exist.
 */
@Tag(name = "Dev session", description = "Dev/test only: switch between sample users without a password")
@RestController
@RequestMapping("/api/dev/session")
@Profile({"dev", "test"})
@SecurityRequirements // public
class DevSessionController {

    private final DevSessionService service;

    DevSessionController(DevSessionService service) {
        this.service = service;
    }

    @Operation(
            summary = "List the dev users",
            description = "The sample users to switch between, and which one the optional Bearer token belongs to.")
    @ApiResponse(responseCode = "200", description = "Dev users and the current user id")
    @GetMapping
    DevSessionResponse session(@AuthenticationPrincipal Jwt jwt) {
        return service.describe(jwt != null ? jwt.getSubject() : null);
    }

    @Operation(summary = "Sign in as a dev user", description = "Issues a token for a sample user, no password.")
    @ApiResponse(responseCode = "200", description = "Signed in")
    @ApiResponse(
            responseCode = "400",
            description = "Unknown dev user id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    TokenResponse signIn(@Valid @RequestBody DevSessionRequest request) {
        return service.signInAs(request.userId());
    }
}
