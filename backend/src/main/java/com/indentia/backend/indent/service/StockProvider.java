package com.indentia.backend.indent.service;

import java.util.Collection;
import java.util.Map;

/**
 * Where current stock comes from. Read-only: creating or submitting an indent never changes stock (BR-04).
 * The default implementation reads {@code stock_master}; another source (an ERP, a test double) can replace it
 * without touching the indent services.
 */
public interface StockProvider {

    /**
     * Stock for each requested item id. Every id gets an entry, with a {@code null} quantity when unknown.
     *
     * @throws com.indentia.backend.common.exception.AppException {@code STOCK_UNAVAILABLE} when the source fails
     */
    Map<Long, StockEntry> getStock(Collection<Long> itemIds);
}
