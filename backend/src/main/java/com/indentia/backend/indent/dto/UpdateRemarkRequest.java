package com.indentia.backend.indent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Changes the remark of a Draft. An empty remark clears it. */
public record UpdateRemarkRequest(
        @NotBlank(message = "Version is required.") String version,

        @Size(max = LineRules.TEXT_MAX, message = "Remark is too long.")
        String remark) {}
