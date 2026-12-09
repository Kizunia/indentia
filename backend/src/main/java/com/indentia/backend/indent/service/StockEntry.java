package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Live stock of one item. {@code quantity} is {@code null} when the stock source has no row for the item
 * ("Not available"); that is not the same as 0.
 */
public record StockEntry(Long itemId, BigDecimal quantity, Instant updatedAt) {

    public static StockEntry unavailable(Long itemId) {
        return new StockEntry(itemId, null, null);
    }

    /** The value stored as a line's snapshot: the schema needs a number, so an unknown stock is stored as 0 (schema-constraints). */
    public BigDecimal snapshotQuantity() {
        return quantity != null ? quantity : BigDecimal.ZERO;
    }
}
