package com.indentia.backend.indent.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IndentDetailInput(
        Long itemId, Long departmentId, String purpose, BigDecimal requiredQuantity, LocalDate requiredDate) {}
