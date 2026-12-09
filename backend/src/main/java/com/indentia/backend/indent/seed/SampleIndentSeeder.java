package com.indentia.backend.indent.seed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.indent.service.CodeGeneratorService;
import com.indentia.backend.user.seed.DemoUsers;

/**
 * SAMPLE indents: the prototype's two demo indents and sixteen spec indents, on their original dates and times,
 * created by the demo users so every role has data to see. Last of the three seeders
 * (reference data 10 -> demo users 20 -> sample indents 30).
 *
 * <p>Each number comes from the daily counter of the indent's own date, so a seeded indent looks like any other.
 * Idempotent: an indent is recognised by its date, time and creator, and skipped (without touching the counter)
 * when it already exists. Draft stays DRAFT; every other prototype status becomes SUBMITTED.
 */
@Component
@Profile({"dev", "test"})
@ConditionalOnBooleanProperty("app.seed.enabled")
@Order(SampleIndentSeeder.ORDER)
class SampleIndentSeeder implements ApplicationRunner {

    static final int ORDER = 30;

    /** How much higher than today's stock the deliberately stale draft remembers it was. */
    private static final BigDecimal STALE_SNAPSHOT_EXTRA = BigDecimal.valueOf(30);

    private static final Logger log = LoggerFactory.getLogger(SampleIndentSeeder.class);

    private final IndentRepository indents;
    private final DepartmentRepository departments;
    private final IndentTypeRepository indentTypes;
    private final ItemRepository items;
    private final StockRepository stock;
    private final CodeGeneratorService codes;

    SampleIndentSeeder(
            IndentRepository indents,
            DepartmentRepository departments,
            IndentTypeRepository indentTypes,
            ItemRepository items,
            StockRepository stock,
            CodeGeneratorService codes) {
        this.indents = indents;
        this.departments = departments;
        this.indentTypes = indentTypes;
        this.items = items;
        this.stock = stock;
        this.codes = codes;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Department> departmentsByName = departments.findAll().stream()
                .collect(Collectors.toMap(Department::getDepartmentName, Function.identity()));
        Map<String, IndentType> typesByName =
                indentTypes.findAll().stream().collect(Collectors.toMap(IndentType::getName, Function.identity()));

        int created = 0;
        for (SampleData.Indent sample : SampleData.INDENTS) {
            if (seed(sample, departmentsByName, typesByName)) {
                created++;
            }
        }
        log.info(
                "Sample indent seeding complete: {} created, {} already present",
                created,
                SampleData.INDENTS.size() - created);
    }

    private boolean seed(
            SampleData.Indent sample, Map<String, Department> departmentsByName, Map<String, IndentType> typesByName) {
        LocalDate date = LocalDate.parse(sample.date());
        LocalTime time = LocalTime.parse(sample.time());
        String creatorEmail = DemoUsers.requireByFullName(sample.creator()).email();
        if (indents.existsByIndentDateAndIndentTimeAndCreatedBy(date, time, creatorEmail)) {
            return false;
        }

        Department header = require(departmentsByName, sample.department(), "department");
        Indent indent = new Indent(
                codes.generateIndentNumber(date),
                require(typesByName, sample.type(), "indent type"),
                date,
                time,
                header,
                creatorEmail,
                sample.remark());
        for (SampleData.Line line : sample.lines()) {
            indent.addDetail(toDetail(sample, line, header, departmentsByName));
        }
        if (!sample.isDraft()) {
            indent.submit();
        }
        indents.save(indent);
        return true;
    }

    private IndentDetail toDetail(
            SampleData.Indent sample,
            SampleData.Line line,
            Department header,
            Map<String, Department> departmentsByName) {
        Item item = items.findFirstByItemName(line.item())
                .orElseThrow(() -> new IllegalStateException("Sample item missing: " + line.item()));
        Department department =
                line.department() == null ? header : require(departmentsByName, line.department(), "department");
        return new IndentDetail(
                item,
                department,
                line.purpose(),
                stockSnapshot(sample, line, item),
                BigDecimal.valueOf(line.quantity()),
                LocalDate.parse(line.requiredDate()));
    }

    /** The stock the user "saw" when entering the line: given, or the item's current stock (+30 for the stale draft). */
    private BigDecimal stockSnapshot(SampleData.Indent sample, SampleData.Line line, Item item) {
        if (line.stockSnapshot() != null) {
            return BigDecimal.valueOf(line.stockSnapshot());
        }
        BigDecimal current = stock.findByItemCode(item.getItemCode())
                .map(row -> row.getCurrentQuantity())
                .orElse(BigDecimal.ZERO);
        return sample.staleStockSnapshot() ? current.add(STALE_SNAPSHOT_EXTRA) : current;
    }

    private static <T> T require(Map<String, T> byName, String name, String what) {
        T value = byName.get(name);
        if (value == null) {
            throw new IllegalStateException("Sample " + what + " missing: " + name);
        }
        return value;
    }
}
