package com.indentia.backend.indent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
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
import com.indentia.backend.common.exception.BusinessRuleException;
import com.indentia.backend.common.exception.ResourceNotFoundException;
import com.indentia.backend.indent.dto.CreateIndentCommand;
import com.indentia.backend.indent.dto.DraftDetailUpdate;
import com.indentia.backend.indent.dto.IndentDetailInput;
import com.indentia.backend.indent.dto.UpdateIndentCommand;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentDetailRepository;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.indent.service.CodeGeneratorService;
import com.indentia.backend.indent.service.IndentService;
import com.indentia.backend.indent.service.ItemService;
import com.indentia.backend.indent.service.StockService;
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
    private StockService stockService;

    @Autowired
    private IndentService indentService;

    @Autowired
    private CodeGeneratorService codeGeneratorService;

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

    @Test
    void flywayAppliedV1V2AndV3() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version IN ('1', '2', '3') AND success = TRUE",
                Integer.class);
        assertThat(count).isEqualTo(3);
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

        assertThat(stockService.getCurrentQuantity(item.getItemCode())).isEqualByComparingTo("15.375");
        assertThat(stockService.getCurrentQuantity("ITM-999999")).isEqualByComparingTo("0");

        Stock negative = stockRepository.findByItemCode(item.getItemCode()).orElseThrow();
        negative.setCurrentQuantity(new BigDecimal("-0.001"));
        assertThatThrownBy(() -> stockRepository.saveAndFlush(negative))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void referencedItemAndDepartmentCannotBePhysicallyDeleted() {
        Item item = itemService.createItem("Valve", "1-inch", null, "NOS");
        LocalDate today = LocalDate.of(2026, 12, 9);
        indentService.createDraftIndent(new CreateIndentCommand(
                indentType.getId(),
                today,
                LocalTime.NOON,
                department.getId(),
                "Engineer",
                null,
                List.of(new IndentDetailInput(
                        item.getId(), department.getId(), "Line", new BigDecimal("1.000"), today.plusDays(1)))));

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
        Indent indent = indentService.createDraftIndent(new CreateIndentCommand(
                indentType.getId(),
                today,
                LocalTime.NOON,
                department.getId(),
                "Engineer",
                null,
                List.of(new IndentDetailInput(
                        item.getId(), department.getId(), "Line", new BigDecimal("1.000"), today.plusDays(1)))));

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
                tasks.add(() -> codeGeneratorService.generateIndentNumber(date));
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
    void concurrentDraftEditAndSubmissionPreserveSubmittedState() throws Exception {
        Item item = itemService.createItem("Gasket", "Rubber", null, "NOS");
        LocalDate today = LocalDate.of(2026, 12, 9);
        Indent indent = indentService.createDraftIndent(new CreateIndentCommand(
                indentType.getId(),
                today,
                LocalTime.NOON,
                department.getId(),
                "Engineer",
                null,
                List.of(new IndentDetailInput(
                        item.getId(), department.getId(), "Pump", new BigDecimal("2.000"), today.plusDays(2)))));
        Long detailId = indent.getDetails().getFirst().getId();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> submitFuture = pool.submit(() -> {
                ready.countDown();
                go.await();
                indentService.submitIndent(indent.getId());
                return null;
            });
            Future<?> editFuture = pool.submit(() -> {
                ready.countDown();
                go.await();
                try {
                    indentService.updateDraftIndent(
                            indent.getId(),
                            new UpdateIndentCommand(List.of(new DraftDetailUpdate(
                                    detailId, "Updated", new BigDecimal("5.000"), today.plusDays(4), "SET"))));
                } catch (BusinessRuleException expectedWhenSubmittedFirst) {
                    // Acceptable when submit wins the pessimistic lock first
                }
                return null;
            });

            ready.await();
            go.countDown();
            submitFuture.get();
            editFuture.get();

            Indent reloaded = indentService.getIndent(indent.getId());
            assertThat(reloaded.getStatus()).isEqualTo(IndentStatus.SUBMITTED);
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void indentSnapshotsDraftUnitEditingDetailRemovalAndHardDeleteCascade() {
        Item item = itemService.createItem("Bearing 6205", "Deep Groove", "DRW-B1", "NOS");
        Stock stock = stockRepository.findByItemCode(item.getItemCode()).orElseThrow();
        stock.setCurrentQuantity(new BigDecimal("4.250"));
        stockRepository.saveAndFlush(stock);

        LocalDate today = LocalDate.of(2026, 12, 9);
        assertThatThrownBy(() -> indentService.createDraftIndent(new CreateIndentCommand(
                        indentType.getId(),
                        today,
                        LocalTime.NOON,
                        department.getId(),
                        "Engineer A",
                        null,
                        List.of(new IndentDetailInput(
                                item.getId(),
                                department.getId(),
                                "Bad scale",
                                new BigDecimal("1.2345"),
                                today.plusDays(2))))))
                .isInstanceOf(BusinessRuleException.class);

        Indent indent = indentService.createDraftIndent(new CreateIndentCommand(
                indentType.getId(),
                today,
                LocalTime.of(14, 0),
                department.getId(),
                "Engineer A",
                "Line repair",
                List.of(
                        new IndentDetailInput(
                                item.getId(),
                                department.getId(),
                                "Motor 1",
                                new BigDecimal("1.250"),
                                today.plusDays(2)),
                        new IndentDetailInput(
                                item.getId(),
                                department.getId(),
                                "Motor 2",
                                new BigDecimal("2.750"),
                                today.plusDays(4)))));

        assertThat(indent.getStatus()).isEqualTo(IndentStatus.DRAFT);
        assertThat(indent.getDetails()).hasSize(2);

        Long firstDetailId = indent.getDetails().get(0).getId();
        Long secondDetailId = indent.getDetails().get(1).getId();

        // Removing non-existent detail ID throws ResourceNotFoundException even before last-detail check
        assertThatThrownBy(() -> indentService.removeDetailFromDraft(indent.getId(), 999999L))
                .isInstanceOf(ResourceNotFoundException.class);

        // Removing one detail when 2 exist succeeds
        indentService.removeDetailFromDraft(indent.getId(), secondDetailId);

        // Edit draft detail unit without changing ItemMaster unit or Indent header
        indentService.updateDraftIndent(
                indent.getId(),
                new UpdateIndentCommand(List.of(new DraftDetailUpdate(
                        firstDetailId, "Motor 1 updated", new BigDecimal("1.500"), today.plusDays(3), "BOX"))));

        itemService.updateItem(item.getId(), "Bearing 6205 Updated", "Sealed", "DRW-B2", "PCS");

        Indent reloaded = indentService.getIndent(indent.getId());
        IndentDetail firstDetail = reloaded.getDetails().getFirst();
        assertThat(firstDetail.getItemName()).isEqualTo("Bearing 6205");
        assertThat(firstDetail.getSpecification()).isEqualTo("Deep Groove");
        assertThat(firstDetail.getDrawingNumber()).isEqualTo("DRW-B1");
        assertThat(firstDetail.getUnit()).isEqualTo("BOX");
        assertThat(firstDetail.getCurrentStockAtEntry()).isEqualByComparingTo("4.250");
        assertThat(firstDetail.getRequiredQuantity()).isEqualByComparingTo("1.500");

        indentService.submitIndent(reloaded.getId());
        Indent submitted = indentService.getIndent(reloaded.getId());
        assertThat(submitted.getStatus()).isEqualTo(IndentStatus.SUBMITTED);
        assertThat(stockService.getCurrentQuantity(item.getItemCode())).isEqualByComparingTo("4.250");

        assertThatThrownBy(() -> indentService.updateDraftIndent(
                        submitted.getId(),
                        new UpdateIndentCommand(List.of(new DraftDetailUpdate(
                                firstDetailId, "Blocked", new BigDecimal("1.000"), today.plusDays(2), "NOS")))))
                .isInstanceOf(BusinessRuleException.class);

        indentService.deleteIndent(submitted.getId());
        assertThat(indentRepository.findById(submitted.getId())).isEmpty();
        assertThat(indentDetailRepository.findAllByIndentIdOrderByIdAsc(submitted.getId()))
                .isEmpty();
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
