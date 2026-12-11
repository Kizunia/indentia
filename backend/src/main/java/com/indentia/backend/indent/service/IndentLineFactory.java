package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.indentia.backend.indent.dto.CreateLineRequest;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.entity.Item;

/**
 * Builds a line from a request. Everything about the item (code, name, specification, drawing number) comes from
 * the item master and the stock snapshot from the {@link StockProvider}; nothing of it is taken from the client.
 */
@Component
public class IndentLineFactory {

    private final MasterLookup masters;

    public IndentLineFactory(MasterLookup masters) {
        this.masters = masters;
    }

    /**
     * @param path          where the line sits in the request ({@code items.0} or {@code line}), for field errors
     * @param headerDepartment used when the line names no department of its own
     * @param stock         stock read before the transaction, by item id
     */
    public IndentDetail build(
            CreateLineRequest line, String path, Department headerDepartment, Map<Long, StockEntry> stock) {
        Department department = line.departmentId() == null
                ? headerDepartment
                : masters.department(line.departmentId(), path + ".departmentId");
        String unit = masters.unit(line.unit(), path + ".unit");
        Item item = masters.item(line.itemId(), path + ".itemId");
        StockEntry entry = stock.getOrDefault(item.getId(), StockEntry.unavailable(item.getId()));
        IndentDetail detail = new IndentDetail(
                item,
                department,
                TextCleaner.clean(line.purpose()),
                entry.snapshotQuantity(),
                quantity(line.requiredQuantity()),
                line.requiredDate());
        detail.setUnit(unit);
        return detail;
    }

    /** Parses the validated quantity string; the column holds three decimals. */
    static BigDecimal quantity(String text) {
        return new BigDecimal(text.trim()).setScale(3, java.math.RoundingMode.UNNECESSARY);
    }
}
