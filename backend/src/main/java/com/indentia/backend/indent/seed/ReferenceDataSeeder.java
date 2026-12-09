package com.indentia.backend.indent.seed;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.indent.service.CodeGeneratorService;

/**
 * SAMPLE reference data: departments, indent types, and items with their opening stock.
 * First of the three seeders (reference data 10 -> demo users 20 -> sample indents 30).
 *
 * <p>Enabled by {@code app.seed.enabled}, dev and test profiles only. Idempotent: departments are matched by
 * code, indent types by name, items by name, so running twice adds nothing.
 */
@Component
@Profile({"dev", "test"})
@ConditionalOnBooleanProperty("app.seed.enabled")
@Order(ReferenceDataSeeder.ORDER)
class ReferenceDataSeeder implements ApplicationRunner {

    static final int ORDER = 10;

    private static final Logger log = LoggerFactory.getLogger(ReferenceDataSeeder.class);

    private final DepartmentRepository departments;
    private final IndentTypeRepository indentTypes;
    private final ItemRepository items;
    private final StockRepository stock;
    private final CodeGeneratorService codes;

    ReferenceDataSeeder(
            DepartmentRepository departments,
            IndentTypeRepository indentTypes,
            ItemRepository items,
            StockRepository stock,
            CodeGeneratorService codes) {
        this.departments = departments;
        this.indentTypes = indentTypes;
        this.items = items;
        this.stock = stock;
        this.codes = codes;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long newDepartments =
                SampleData.DEPARTMENTS.stream().filter(this::seedDepartment).count();
        long newTypes =
                SampleData.INDENT_TYPES.stream().filter(this::seedIndentType).count();
        long newItems = Stream.concat(SampleData.BASE_ITEMS.stream(), SampleData.NEW_ITEMS.stream())
                .filter(this::seedItem)
                .count();
        log.info(
                "Reference data seeding complete: {} departments, {} indent types, {} items added",
                newDepartments,
                newTypes,
                newItems);
    }

    private boolean seedDepartment(SampleData.Department sample) {
        if (departments.findByDepartmentCode(sample.code()).isPresent()) {
            return false;
        }
        departments.save(new Department(sample.code(), sample.name()));
        return true;
    }

    private boolean seedIndentType(String name) {
        if (indentTypes.findByNameIgnoreCase(name).isPresent()) {
            return false;
        }
        indentTypes.save(new IndentType(name));
        return true;
    }

    /** Creates the item and its stock row unless an item with this name exists. Returns whether it was created. */
    private boolean seedItem(SampleData.Item sample) {
        if (items.findFirstByItemName(sample.name()).isPresent()) {
            return false;
        }
        Item item = items.save(new Item(
                codes.generateItemCode(),
                sample.name(),
                blankToNull(sample.specification()),
                blankToNull(sample.drawingNumber()),
                sample.unit()));
        stock.save(new Stock(item.getItemCode(), BigDecimal.valueOf(sample.stock())));
        return true;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
