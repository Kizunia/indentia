package com.indentia.backend.auth.dev.dto;

import jakarta.validation.constraints.NotBlank;

/** Which dev user to sign in as. */
public record DevSessionRequest(@NotBlank String userId) {}
