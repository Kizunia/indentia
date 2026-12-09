package com.indentia.backend.indent.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.BusinessRuleException;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.StockRepository;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    public BigDecimal getCurrentQuantity(String itemCode) {
        BigDecimal quantity = stockRepository
                .findByItemCode(itemCode)
                .map(Stock::getCurrentQuantity)
                .orElse(BigDecimal.ZERO);
        if (quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Current stock cannot be negative for item: " + itemCode);
        }
        return quantity;
    }

    @Transactional
    public Stock initializeZeroStock(String itemCode) {
        return stockRepository.save(new Stock(itemCode, BigDecimal.ZERO));
    }
}
