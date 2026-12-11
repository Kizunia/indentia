package com.indentia.backend.indent.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Adds one line to a Draft. */
public record AddLineRequest(
        @NotBlank(message = "Version is required.") String version,
        @NotNull(message = "Select a valid item.") @Valid CreateLineRequest line) {}
