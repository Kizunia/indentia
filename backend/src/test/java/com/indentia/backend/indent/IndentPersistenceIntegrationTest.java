package com.indentia.backend.indent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import com.indentia.backend.TestcontainersConfiguration;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentDetailRepository;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.indent.service.ItemService;
import com.indentia.backend.indent.service.NumberingService;
import com.indentia.backend.user.Role;
import com.indentia.backend.user.User;
import com.indentia.backend.user.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class IndentPersistenceIntegrationTest {

    @Autowired
    private ItemService itemService;

    @Autowired
    private NumberingService numberingService;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private IndentTypeRepository indentTypeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private IndentRepository indentRepository;

    @Autowired
    private IndentDetailRepository indentDetailRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private IndentType indentType;
    private Department department;

    @BeforeEach
    void setUp() {
        indentDetailRepository.deleteAll();
        indentRepository.deleteAll();
        stockRepository.deleteAll();
        itemRepository.deleteAll();
        departmentRepository.deleteAll();
        indentTypeRepository.deleteAll();

        indentType = indentTypeRepository.save(new IndentType("Purchase"));
        department = departmentRepository.save(new Department("PROD", "Production"));
    }

    /** Saves a one-line Draft straight through the repository: these tests are about the schema, not the services. */
    private Indent persistIndent(Item item) {
        LocalDate today = LocalDate.of(2026, 12, 9);
        Indent indent = new Indent(
                "IND-20261209-" + System.nanoTime() % 10000,
                indentType,
                today,
                LocalTime.NOON,
                department,
                "engineer@ex.com",
                null);
        indent.addDetail(new IndentDetail(
                item, department, "Line", BigDecimal.ZERO, new BigDecimal("1.000"), today.plusDays(1)));
        indent.markUpdated(java.time.Instant.now());
        return transactionTemplate.execute(status -> indentRepository.saveAndFlush(indent));
    }

    @Test
    void flywayAppliedV1ToV4() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version IN ('1', '2', '3', '4') AND success = TRUE",
                Integer.class);
        assertThat(count).isEqualTo(4);
    }

    @Test
    void itemCreationGeneratesSixDigitCodeAndZeroStock() {
        Item item = itemService.createItem("Hex Bolt", "M8x30", "DRW-88", "NOS");

        assertThat(item.getItemCode()).matches("^ITM-\\d{6}$");
        Stock stock = stockRepository.findByItemCode(item.getItemCode()).orElseThrow();
        assertThat(stock.getCurrentQuantity()).isEqualByComparingTo("0.000");

        itemService.deactivateItem(item.getId());
        assertThat(itemRepository.findAllByActiveTrueOrderByItemNameAsc()).isEmpty();
    }

    @Test
    void itemCreationRollsBackWhenStockInitializationFails() {
        long itemsBefore = itemRepository.count();

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
                    Item item = itemRepository.saveAndFlush(new Item("ITM-900001", "Rollback Item", null, null, "NOS"));
                    stockRepository.saveAndFlush(new Stock(item.getItemCode(), new BigDecimal("-1.000")));
                }))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(itemRepository.count()).isEqualTo(itemsBefore);
    }

    @Test
    void stockRejectsNegativeQuantityAndPersistsFractionalValues() {
        Item item = itemService.createItem("Copper Wire", "2.5mm", null, "MTR");
        Stock stock = stockRepository.findByItemCode(item.getItemCode()).orElseThrow();
        stock.setCurrentQuantity(new BigDecimal("15.375"));
        stockRepository.saveAndFlush(stock);

        assertThat(stockRepository
                        .findByItemCode(item.getItemCode())
                        .orElseThrow()
                        .getCurrentQuantity())
                .isEqualByComparingTo("15.375");
        assertThat(stockRepository.findByItemCode("ITM-999999")).isEmpty();

        Stock negative = stockRepository.findByItemCode(item.getItemCode()).orElseThrow();
        negative.setCurrentQuantity(new BigDecimal("-0.001"));
        assertThatThrownBy(() -> stockRepository.saveAndFlush(negative))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void referencedItemAndDepartmentCannotBePhysicallyDeleted() {
        Item item = itemService.createItem("Valve", "1-inch", null, "NOS");
        LocalDate today = LocalDate.of(2026, 12, 9);
        persistIndent(item);

        assertThatThrownBy(() -> {
                    itemRepository.deleteById(item.getId());
                    itemRepository.flush();
                })
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> {
                    departmentRepository.deleteById(department.getId());
                    departmentRepository.flush();
                })
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsZeroOrNegativeRequiredQuantity() {
        Item item = itemService.createItem("Nut", "M10", null, "NOS");
        LocalDate today = LocalDate.of(2026, 12, 9);
        Indent indent = persistIndent(item);

        assertThatThrownBy(() -> jdbcTemplate.update(
                        """
                        INSERT INTO indent_details_master
                        (indent_id, item_id, item_code, item_name, department_id, current_stock_at_entry, required_quantity, required_date, unit)
                        VALUES (?, ?, ?, ?, ?, 0.000, 0.000, ?, ?)
                        """,
                        indent.getId(),
                        item.getId(),
                        item.getItemCode(),
                        item.getItemName(),
                        department.getId(),
                        today.plusDays(2),
                        item.getUnit()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void concurrentIndentNumberGenerationProducesUniqueDailyNumbers() throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 9);
        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                tasks.add(() -> transactionTemplate.execute(status -> numberingService.nextIndentNumber(date)));
            }
            List<Future<String>> futures = pool.invokeAll(tasks);
            Set<String> generated = new HashSet<>();
            for (Future<String> future : futures) {
                generated.add(future.get());
            }
            assertThat(generated).hasSize(threads);
            assertThat(generated).allSatisfy(num -> assertThat(num).startsWith("IND-20261209-"));
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void usersEnforceCaseInsensitiveEmailUniqueness() {
        String email = "casecheck@ex.com";
        userRepository.saveAndFlush(new User(email, "{noop}pw", "Case User", Role.USER));

        assertThatThrownBy(() ->
                        userRepository.saveAndFlush(new User("CaseCheck@EX.com", "{noop}pw", "Duplicate", Role.USER)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
