package com.indentia.backend.indent.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * One line of a new indent, or a line added to a Draft. Item name, code, specification, drawing number and the
 * stock snapshot are never sent: the server takes them from the item master and the stock provider (R10).
 *
 * @param requiredQuantity a string such as {@code "12.5"}: up to 12 integer and 3 decimal digits, greater than 0
 */
public record CreateLineRequest(
        @NotNull(message = LineRules.ITEM) @Positive(message = LineRules.ITEM)
        Long itemId,

        @Positive(message = LineRules.DEPARTMENT) Long departmentId,

        @Size(max = LineRules.TEXT_MAX, message = LineRules.PURPOSE_LONG)
        String purpose,

        @NotBlank(message = LineRules.QUANTITY)
        @Pattern(regexp = LineRules.QUANTITY_PATTERN, message = LineRules.QUANTITY)
        String requiredQuantity,

        @NotBlank(message = LineRules.UNIT) @Size(max = 30, message = LineRules.UNIT)
        String unit,

        @NotNull(message = LineRules.DATE) LocalDate requiredDate) {}
