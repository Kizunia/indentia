package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.config.IndentProperties;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.dto.ItemOptionResponse;
import com.indentia.backend.indent.dto.ItemSearchField;
import com.indentia.backend.indent.dto.ItemSearchResponse;
import com.indentia.backend.indent.dto.StockEntryResponse;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.ItemSpecs;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.security.CurrentUser;

@Service
public class ItemService {

    private static final int MAX_STOCK_IDS = 200;

    private final ItemRepository itemRepository;
    private final NumberingService numbering;
    private final StockRepository stockRepository;
    private final StockProvider stockProvider;
    private final AccessPolicy policy;
    private final IndentProperties properties;

    public ItemService(
            ItemRepository itemRepository,
            NumberingService numbering,
            StockRepository stockRepository,
            StockProvider stockProvider,
            AccessPolicy policy,
            IndentProperties properties) {
        this.itemRepository = itemRepository;
        this.numbering = numbering;
        this.stockRepository = stockRepository;
        this.stockProvider = stockProvider;
        this.policy = policy;
        this.properties = properties;
    }

    /**
     * The item picker: active items only. Names or codes that start with the term come first, then those that
     * contain it. {@code field} limits the match to the name or the code box; without it both are searched.
     * At most {@code app.indent.item-search-limit} items, plus {@code hasMore}.
     */
    @Transactional(readOnly = true)
    public ItemSearchResponse search(CurrentUser user, String q, ItemSearchField field) {
        requireItemAccess(user);
        String term = q == null ? "" : q.trim();
        if (term.length() > 100) {
            throw AppException.validation("q", "Search is too long.");
        }
        int limit = properties.itemSearchLimit();
        Sort order = field == ItemSearchField.CODE ? Sort.by("itemCode", "id") : Sort.by("itemName", "id");

        List<Item> rows;
        if (term.isEmpty()) {
            rows = fetch(ItemSpecs.active(), order, limit + 1);
        } else {
            List<Item> starts = fetch(ItemSpecs.active().and(ItemSpecs.startsWith(field, term)), order, limit + 1);
            rows = new ArrayList<>(starts);
            if (rows.size() < limit + 1) {
                Specification<Item> rest = ItemSpecs.active()
                        .and(ItemSpecs.contains(field, term))
                        .and(ItemSpecs.idNotIn(starts.stream().map(Item::getId).toList()));
                rows.addAll(fetch(rest, order, limit + 1 - rows.size()));
            }
        }
        List<ItemOptionResponse> items =
                rows.stream().limit(limit).map(ItemService::toOption).toList();
        return new ItemSearchResponse(items, rows.size() > limit);
    }

    /** Current stock for up to 200 items, one entry per requested id in order. Never writes (BR-04). */
    @Transactional(readOnly = true)
    public List<StockEntryResponse> stock(CurrentUser user, List<Long> itemIds) {
        requireItemAccess(user);
        if (itemIds == null || itemIds.isEmpty()) {
            throw AppException.validation("itemIds", "Select at least one item.");
        }
        if (itemIds.size() > MAX_STOCK_IDS) {
            throw AppException.validation("itemIds", "Too many items requested.");
        }
        if (itemIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw AppException.validation("itemIds", "Select a valid item.");
        }
        Map<Long, StockEntry> stock = stockProvider.getStock(itemIds);
        return itemIds.stream()
                .map(id -> stock.getOrDefault(id, StockEntry.unavailable(id)))
                .map(e -> new StockEntryResponse(
                        e.itemId(), e.quantity() == null ? null : IndentMapper.quantity(e.quantity()), e.updatedAt()))
                .toList();
    }

    private void requireItemAccess(CurrentUser user) {
        policy.authorize(user, Action.VIEW);
        if (!policy.can(user, Action.CREATE) && !policy.can(user, Action.EDIT)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private List<Item> fetch(Specification<Item> spec, Sort order, int limit) {
        return itemRepository.findBy(spec, q -> q.sortBy(order).limit(limit).all());
    }

    private static ItemOptionResponse toOption(Item item) {
        return new ItemOptionResponse(
                item.getId(),
                item.getItemCode(),
                item.getItemName(),
                item.getSpecification(),
                item.getDrawingNumber(),
                item.getUnit());
    }

    @Transactional
    public Item createItem(String itemName, String specification, String drawingNumber, String unit) {
        if (itemName == null || itemName.isBlank()) {
            throw AppException.validation("itemName", "Enter an item name.");
        }
        if (unit == null || unit.isBlank()) {
            throw AppException.validation("unit", "Select a valid unit.");
        }
        String itemCode = numbering.nextItemCode();
        Item item = itemRepository.save(new Item(itemCode, itemName.trim(), specification, drawingNumber, unit.trim()));
        stockRepository.save(new Stock(item.getItemCode(), BigDecimal.ZERO));
        return item;
    }

    @Transactional
    public Item updateItem(Long itemId, String itemName, String specification, String drawingNumber, String unit) {
        if (itemName == null || itemName.isBlank()) {
            throw AppException.validation("itemName", "Enter an item name.");
        }
        if (unit == null || unit.isBlank()) {
            throw AppException.validation("unit", "Select a valid unit.");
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
        return itemRepository.findById(itemId).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<Item> getActiveItems() {
        return itemRepository.findAllByActiveTrueOrderByItemNameAsc();
    }
}
