package com.indentia.backend.indent.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Changes some fields of one line of a Draft; at least one besides {@code version} must be present. */
public record UpdateLineRequest(
        @NotBlank(message = "Version is required.") String version,

        @Size(max = LineRules.TEXT_MAX, message = LineRules.PURPOSE_LONG)
        String purpose,

        @Pattern(regexp = LineRules.QUANTITY_PATTERN, message = LineRules.QUANTITY)
        String requiredQuantity,

        LocalDate requiredDate,
        @Size(min = 1, max = 30, message = LineRules.UNIT) String unit,
        @Positive(message = LineRules.DEPARTMENT) Long departmentId) {

    public boolean hasChange() {
        return purpose != null
                || requiredQuantity != null
                || requiredDate != null
                || unit != null
                || departmentId != null;
    }
}
