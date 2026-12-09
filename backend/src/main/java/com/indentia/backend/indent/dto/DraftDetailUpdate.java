package com.indentia.backend.indent.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DraftDetailUpdate(
        Long detailId, String purpose, BigDecimal requiredQuantity, LocalDate requiredDate, String unit) {}
