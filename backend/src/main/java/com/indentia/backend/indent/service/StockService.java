package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;

/** The default {@link StockProvider}: item id, to {@code item_master} code, to {@code stock_master} row. */
@Service
public class StockService implements StockProvider {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final StockRepository stockRepository;
    private final ItemRepository itemRepository;

    public StockService(StockRepository stockRepository, ItemRepository itemRepository) {
        this.stockRepository = stockRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, StockEntry> getStock(Collection<Long> itemIds) {
        Map<Long, StockEntry> result = new LinkedHashMap<>();
        itemIds.forEach(id -> result.put(id, StockEntry.unavailable(id)));
        if (itemIds.isEmpty()) {
            return result;
        }
        try {
            List<Item> items = itemRepository.findAllById(itemIds);
            Map<String, Stock> byCode = new HashMap<>();
            stockRepository
                    .findAllByItemCodeIn(items.stream().map(Item::getItemCode).toList())
                    .forEach(row -> byCode.put(row.getItemCode(), row));
            for (Item item : items) {
                Stock row = byCode.get(item.getItemCode());
                if (row != null) {
                    result.put(
                            item.getId(), new StockEntry(item.getId(), row.getCurrentQuantity(), row.getUpdatedAt()));
                }
            }
            return result;
        } catch (DataAccessException ex) {
            log.error("Stock lookup failed", ex);
            throw new AppException(ErrorCode.STOCK_UNAVAILABLE);
        }
    }

    /** Gives a newly created item its stock row, at zero. Not part of any indent path. */
    @Transactional
    public Stock initializeZeroStock(String itemCode) {
        return stockRepository.save(new Stock(itemCode, BigDecimal.ZERO));
    }
}
