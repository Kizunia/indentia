package com.indentia.backend.indent.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.BusinessRuleException;
import com.indentia.backend.common.exception.ResourceNotFoundException;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.repository.ItemRepository;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final StockService stockService;

    public ItemService(
            ItemRepository itemRepository, CodeGeneratorService codeGeneratorService, StockService stockService) {
        this.itemRepository = itemRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.stockService = stockService;
    }

    @Transactional
    public Item createItem(String itemName, String specification, String drawingNumber, String unit) {
        if (itemName == null || itemName.isBlank()) {
            throw new BusinessRuleException("Item name is required");
        }
        if (unit == null || unit.isBlank()) {
            throw new BusinessRuleException("Unit is required");
        }
        String itemCode = codeGeneratorService.generateItemCode();
        Item item = itemRepository.save(new Item(itemCode, itemName.trim(), specification, drawingNumber, unit.trim()));
        stockService.initializeZeroStock(item.getItemCode());
        return item;
    }

    @Transactional
    public Item updateItem(Long itemId, String itemName, String specification, String drawingNumber, String unit) {
        if (itemName == null || itemName.isBlank()) {
            throw new BusinessRuleException("Item name is required");
        }
        if (unit == null || unit.isBlank()) {
            throw new BusinessRuleException("Unit is required");
        }
        Item item = getItem(itemId);
        item.setItemName(itemName.trim());
        item.setSpecification(specification);
        item.setDrawingNumber(drawingNumber);
        item.setUnit(unit.trim());
        return itemRepository.save(item);
    }

    @Transactional
    public void deactivateItem(Long itemId) {
        Item item = getItem(itemId);
        item.deactivate();
        itemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public Item getItem(Long itemId) {
        return itemRepository.findById(itemId).orElseThrow(() -> new ResourceNotFoundException("Item", itemId));
    }

    @Transactional(readOnly = true)
    public List<Item> getActiveItems() {
        return itemRepository.findAllByActiveTrueOrderByItemNameAsc();
    }
}
