package com.indentia.backend.indent.seed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;

import com.indentia.backend.SeededIntegrationTest;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;
import com.indentia.backend.user.User;
import com.indentia.backend.user.UserRepository;
import com.indentia.backend.user.seed.DemoUser;
import com.indentia.backend.user.seed.DemoUserSeeder;
import com.indentia.backend.user.seed.DemoUsers;

import static org.assertj.core.api.Assertions.assertThat;

/** Phase 1 exit gate: a dev start seeds everything, and a second start seeds nothing more. */
class SeedingIntegrationTest extends SeededIntegrationTest {

    @Autowired
    ReferenceDataSeeder referenceDataSeeder;

    @Autowired
    DemoUserSeeder demoUserSeeder;

    @Autowired
    SampleIndentSeeder sampleIndentSeeder;

    @Autowired
    DepartmentRepository departments;

    @Autowired
    IndentTypeRepository indentTypes;

    @Autowired
    ItemRepository items;

    @Autowired
    StockRepository stock;

    @Autowired
    UserRepository users;

    @Autowired
    IndentRepository indents;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void seedsTheReferenceData() {
        assertThat(departments.findAll())
                .extracting("departmentCode")
                .containsExactlyInAnyOrder("PRODUCTION", "MAINTENANCE", "QUALITY_CONTROL", "STORES", "ADMINISTRATION");
        assertThat(indentTypes.findAll())
                .extracting("name")
                .containsExactlyInAnyOrder("Purchase", "Maintenance", "Production", "Consumables");
        assertThat(items.count()).isEqualTo(28); // 8 base items + 20 more
        assertThat(stock.count()).isEqualTo(28); // one stock row per item
    }

    @Test
    void itemCodesComeFromTheSequenceAndZeroStockIsKept() {
        assertThat(items.findFirstByItemName("Mild Steel Rod 12mm")
                        .orElseThrow()
                        .getItemCode())
                .matches("ITM-\\d{6}");
        assertThat(quantityOf("Flat Washer M12")).isEqualByComparingTo("0");
        assertThat(quantityOf("Thinner")).isEqualByComparingTo("0");
        assertThat(quantityOf("Safety Shoes (Steel Toe)")).isEqualByComparingTo("3"); // low stock, deliberate
        assertThat(quantityOf("Mild Steel Rod 12mm")).isEqualByComparingTo("500");
    }

    @Test
    void seedsTheSixDemoUsersWithTheirDepartments() {
        for (DemoUser demo : DemoUsers.ALL) {
            User user = users.findByEmailIgnoreCase(demo.email()).orElseThrow();
            assertThat(user.getRole()).isEqualTo(demo.role());
            assertThat(user.getFullName()).isEqualTo(demo.fullName());
            Long expectedDepartment = demo.departmentCode() == null
                    ? null
                    : departments
                            .findByDepartmentCode(demo.departmentCode())
                            .orElseThrow()
                            .getId();
            assertThat(user.getDepartmentId()).as(demo.email()).isEqualTo(expectedDepartment);
        }
    }

    @Test
    void seedsTheEighteenSampleIndentsWithTheMappedStatuses() {
        List<Indent> all = indents.findAll();

        assertThat(all).hasSize(18);
        assertThat(all.stream().filter(i -> i.getStatus() == IndentStatus.DRAFT))
                .hasSize(4);
        assertThat(all.stream().filter(i -> i.getStatus() == IndentStatus.SUBMITTED))
                .hasSize(14);
        List<String> creators = DemoUsers.ALL.stream().map(DemoUser::email).toList();
        assertThat(all).allSatisfy(indent -> assertThat(creators).contains(indent.getCreatedBy()));
    }

    @Test
    void numbersComeFromTheDailyCounterOfEachIndentsOwnDate() {
        // Two sample indents share 2026-09-24, so that day's counter reached 2; every other day only 1.
        assertThat(indents.findByIndentNumber("IND-20260924-0001")).isPresent();
        assertThat(indents.findByIndentNumber("IND-20260924-0002")).isPresent();
        assertThat(indents.findByIndentNumber("IND-20261001-0001")).isPresent();
        assertThat(counter("2026-09-24")).isEqualTo(2);
        assertThat(counter("2026-10-01")).isEqualTo(1);
        assertThat(indents.findByIndentNumber("IND-20261028-0001").orElseThrow().getIndentDate())
                .isEqualTo(LocalDate.of(2026, 10, 28));
    }

    @Test
    void keepsTheDeliberatelyStaleStockSnapshot() {
        Indent stale = indents.findByIndentNumber("IND-20261028-0001").orElseThrow();
        Indent withDetails = indents.findWithDetailsById(stale.getId()).orElseThrow();

        assertThat(withDetails.getStatus()).isEqualTo(IndentStatus.DRAFT);
        assertThat(withDetails.getRemark()).startsWith("Stock snapshot is stale");
        // Ball Bearing 6205 has 120 in stock; the draft remembers 150.
        assertThat(withDetails.getDetails()).singleElement().satisfies(line -> {
            assertThat(line.getItemName()).isEqualTo("Ball Bearing 6205");
            assertThat(line.getCurrentStockAtEntry()).isEqualByComparingTo("150");
        });
    }

    @Test
    void aLineCanHaveADepartmentOtherThanTheHeaders() {
        Indent neha = indents.findByIndentNumber("IND-20261015-0001").orElseThrow();
        Indent withDetails = indents.findWithDetailsById(neha.getId()).orElseThrow();

        assertThat(withDetails.getDepartment().getDepartmentCode()).isEqualTo("MAINTENANCE");
        assertThat(withDetails.getDetails())
                .extracting(line -> line.getDepartment().getDepartmentCode())
                .containsExactly("MAINTENANCE", "PRODUCTION");
    }

    @Test
    void runningTheSeedersAgainAddsNothingAndLeavesTheCountersAlone() throws Exception {
        long departmentCount = departments.count();
        long itemCount = items.count();
        long stockCount = stock.count();
        long userCount = users.count();
        long indentCount = indents.count();
        int counterRows = jdbc.queryForObject("SELECT count(*) FROM indent_number_counter", Integer.class);
        long counterSum = jdbc.queryForObject("SELECT sum(last_value) FROM indent_number_counter", Long.class);
        long sequence = jdbc.queryForObject("SELECT last_value FROM seq_item_code", Long.class);

        var arguments = new DefaultApplicationArguments();
        referenceDataSeeder.run(arguments);
        demoUserSeeder.run(arguments);
        sampleIndentSeeder.run(arguments);

        assertThat(departments.count()).isEqualTo(departmentCount);
        assertThat(items.count()).isEqualTo(itemCount);
        assertThat(stock.count()).isEqualTo(stockCount);
        assertThat(users.count()).isEqualTo(userCount);
        assertThat(indents.count()).isEqualTo(indentCount);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM indent_number_counter", Integer.class))
                .isEqualTo(counterRows);
        assertThat(jdbc.queryForObject("SELECT sum(last_value) FROM indent_number_counter", Long.class))
                .as("a skipped indent must not consume a number")
                .isEqualTo(counterSum);
        assertThat(jdbc.queryForObject("SELECT last_value FROM seq_item_code", Long.class))
                .as("a skipped item must not consume a code")
                .isEqualTo(sequence);
    }

    @Test
    void theSeedersRunInTheDocumentedOrder() {
        assertThat(ReferenceDataSeeder.ORDER).isLessThan(DemoUserSeeder.ORDER);
        assertThat(DemoUserSeeder.ORDER).isLessThan(SampleIndentSeeder.ORDER);
    }

    private BigDecimal quantityOf(String itemName) {
        String code = items.findFirstByItemName(itemName).orElseThrow().getItemCode();
        return stock.findByItemCode(code).orElseThrow().getCurrentQuantity();
    }

    private long counter(String date) {
        return jdbc.queryForObject(
                "SELECT last_value FROM indent_number_counter WHERE counter_date = ?::date", Long.class, date);
    }
}
