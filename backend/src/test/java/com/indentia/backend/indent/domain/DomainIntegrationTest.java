package com.indentia.backend.indent.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.indentia.backend.TestcontainersConfiguration;
import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.CreateIndentRequest;
import com.indentia.backend.indent.dto.CreateLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.service.IndentCommandService;
import com.indentia.backend.indent.service.IndentQueryService;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.UserRepository;
import com.indentia.backend.user.seed.DemoUsers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Base of the domain-service tests (Phase 2): seeded data, a settable clock, and helpers to act as a demo user.
 * The clock starts at 2026-12-09 15:30 in Asia/Kolkata. These tests have their own Spring context and database, so
 * they may create and change indents; they assert against SQL counts rather than fixed totals.
 */
@SpringBootTest(properties = {"app.seed.enabled=true", "app.test.context=domain"})
@Import({TestcontainersConfiguration.class, DomainIntegrationTest.ClockConfig.class})
@ActiveProfiles("test")
public abstract class DomainIntegrationTest {

    /** 2026-12-09T10:00:00Z is 15:30 on 2026-12-09 in Asia/Kolkata. */
    protected static final Instant NOON_UTC = Instant.parse("2026-12-09T10:00:00Z");

    protected static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    @TestConfiguration
    static class ClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(NOON_UTC);
        }
    }

    @Autowired
    protected MutableClock clock;

    @Autowired
    protected IndentCommandService commands;

    @Autowired
    protected IndentQueryService queries;

    @Autowired
    protected ItemRepository items;

    @Autowired
    protected DepartmentRepository departments;

    @Autowired
    protected IndentTypeRepository indentTypes;

    @Autowired
    protected UserRepository users;

    @Autowired
    protected JdbcTemplate jdbc;

    private final AtomicInteger itemCursor = new AtomicInteger();

    @BeforeEach
    void resetClock() {
        clock.set(NOON_UTC);
    }

    // ---- who is acting

    protected CurrentUser employee1() {
        return as("dev-emp-1");
    }

    protected CurrentUser employee2() {
        return as("dev-emp-2");
    }

    protected CurrentUser head() {
        return as("dev-head-1");
    }

    protected CurrentUser purchase() {
        return as("dev-purchase");
    }

    protected CurrentUser store() {
        return as("dev-store");
    }

    protected CurrentUser admin() {
        return as("dev-admin");
    }

    /** The demo user as the access token would describe them. */
    protected CurrentUser as(String demoId) {
        var demo = DemoUsers.findById(demoId).orElseThrow();
        var user = users.findByEmailIgnoreCase(demo.email()).orElseThrow();
        return new CurrentUser(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.getDepartmentId());
    }

    // ---- data

    protected Long typeId() {
        return indentTypes.findAllByActiveTrueOrderByNameAsc().getFirst().getId();
    }

    protected Long departmentId(String code) {
        return departments.findByDepartmentCode(code).orElseThrow().getId();
    }

    /** A different active item on every call, so a test never trips the duplicate rule by accident. */
    protected Item nextItem() {
        List<Item> active = items.findAllByActiveTrueOrderByItemNameAsc();
        return active.get(itemCursor.getAndIncrement() % active.size());
    }

    protected CreateLineRequest line(Item item) {
        return line(item, "2", TODAY.plusDays(3));
    }

    protected CreateLineRequest line(Item item, String quantity, LocalDate requiredDate) {
        return new CreateLineRequest(item.getId(), null, "Spare", quantity, item.getUnit(), requiredDate);
    }

    protected CreateIndentRequest request(boolean submit, CreateLineRequest... lines) {
        return new CreateIndentRequest(typeId(), departmentId("PRODUCTION"), "Remark", submit, List.of(lines));
    }

    /** A one-line Draft created by {@code user} (department Production). */
    protected IndentDetailResponse draft(CurrentUser user) {
        return commands.create(user, request(false, line(nextItem())));
    }

    protected IndentDetailResponse draftWithLines(CurrentUser user, int lines) {
        CreateLineRequest[] requested = new CreateLineRequest[lines];
        for (int i = 0; i < lines; i++) {
            requested[i] = line(nextItem());
        }
        return commands.create(user, request(false, requested));
    }

    protected void setStock(Item item, String quantity) {
        jdbc.update(
                "UPDATE stock_master SET current_quantity = ?, updated_at = now() WHERE item_code = ?",
                new BigDecimal(quantity),
                item.getItemCode());
    }

    protected BigDecimal stockOf(Item item) {
        return jdbc.queryForObject(
                "SELECT current_quantity FROM stock_master WHERE item_code = ?", BigDecimal.class, item.getItemCode());
    }

    // ---- assertions

    protected static void assertFails(ThrowingCallable call, ErrorCode code) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(
                        AppException.class, e -> assertThat(e.code()).isEqualTo(code));
    }

    protected static void assertFieldError(ThrowingCallable call, ErrorCode code, String field, String message) {
        assertThatThrownBy(call).isInstanceOfSatisfying(AppException.class, e -> {
            assertThat(e.code()).isEqualTo(code);
            assertThat(e.fieldErrors()).containsEntry(field, message);
        });
    }
}
