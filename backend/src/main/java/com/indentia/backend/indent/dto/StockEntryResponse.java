package com.indentia.backend.indent.dto;

import java.time.Instant;

/** Live stock of one item; {@code quantity} is null for "Not available" (never 0). */
public record StockEntryResponse(Long itemId, String quantity, Instant updatedAt) {}
