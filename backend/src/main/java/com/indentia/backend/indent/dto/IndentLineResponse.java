package com.indentia.backend.indent.dto;

import java.time.Instant;
import java.time.LocalDate;

/** A line. Quantities are strings with three decimals; {@code currentStock} is the snapshot taken at entry. */
public record IndentLineResponse(
        Long id,
        int lineNumber,
        Long itemId,
        String itemCode,
        String itemName,
        String specification,
        String drawingNumber,
        RefResponse department,
        String purpose,
        String currentStock,
        Instant stockCheckedAt,
        String requiredQuantity,
        String unit,
        LocalDate requiredDate) {}
