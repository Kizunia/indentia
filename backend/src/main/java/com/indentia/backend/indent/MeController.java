package com.indentia.backend.indent;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.indentia.backend.indent.dto.MeResponse;
import com.indentia.backend.indent.service.MeService;
import com.indentia.backend.security.CurrentUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Me", description = "The signed-in user and what they may do")
@RestController
@RequestMapping("/api/me")
class MeController {

    private final MeService meService;

    MeController(MeService meService) {
        this.meService = meService;
    }

    @Operation(
            summary = "Current user and actions",
            description =
                    "The user from the token, plus the indent actions (indent.view, indent.create, ...) they may take.")
    @ApiResponse(responseCode = "200", description = "Current user and allowed actions")
    @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid token",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    MeResponse me(@Parameter(hidden = true) CurrentUser currentUser) {
        return meService.me(currentUser);
    }
}
