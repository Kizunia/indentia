package com.indentia.backend.demo;

import java.util.Map;

import org.springframework.http.ProblemDetail;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Sample role-gated routes showing the authorization pattern.
 * Access rules live in {@code security.SecurityConfig}. Safe to delete once real features exist.
 */
@Tag(name = "Demo", description = "Role-gated sample routes (temporary)")
@ApiResponse(
        responseCode = "401",
        description = "Missing or invalid token",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(
        responseCode = "403",
        description = "Role not allowed",
        content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
@RestController
@RequestMapping("/api/demo")
class DemoController {

    @Operation(summary = "Any authenticated user")
    @GetMapping("/user")
    Map<String, Object> anyUser(Authentication auth) {
        return reply("any authenticated user", auth);
    }

    @Operation(summary = "ADMIN only")
    @GetMapping("/admin")
    Map<String, Object> admin(Authentication auth) {
        return reply("ADMIN", auth);
    }

    @Operation(summary = "APPROVER or ADMIN")
    @GetMapping("/approver")
    Map<String, Object> approver(Authentication auth) {
        return reply("APPROVER or ADMIN", auth);
    }

    @Operation(summary = "STORE_KEEPER or ADMIN")
    @GetMapping("/store")
    Map<String, Object> store(Authentication auth) {
        return reply("STORE_KEEPER or ADMIN", auth);
    }

    private static Map<String, Object> reply(String requires, Authentication auth) {
        return Map.of(
                "requires",
                requires,
                "user",
                auth.getName(),
                "roles",
                auth.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .filter(a -> a != null && a.startsWith("ROLE_"))
                        .toList());
    }
}
