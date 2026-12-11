package com.indentia.backend.indent.domain;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.CreateIndentRequest;
import com.indentia.backend.indent.dto.CreateLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.IndentListQuery;
import com.indentia.backend.indent.dto.IndentPageResponse;
import com.indentia.backend.indent.dto.IndentSummaryResponse;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.enums.IndentStatus;

import static org.assertj.core.api.Assertions.assertThat;

/** List, filters, search, paging and creators (domain rules: list). Expected counts come from SQL, not constants. */
class IndentListIntegrationTest extends DomainIntegrationTest {

    private static IndentListQuery query(
            String search,
            Long type,
            Long dept,
            IndentStatus status,
            String createdBy,
            LocalDate date,
            LocalDate from,
            LocalDate to,
            Integer page) {
        return new IndentListQuery(search, type, dept, status, createdBy, date, from, to, page, null);
    }

    private static IndentListQuery sized(String search, int page, int size) {
        return new IndentListQuery(search, null, null, null, null, null, null, null, page, size);
    }

    private static IndentListQuery page(int page) {
        return query(null, null, null, null, null, null, null, null, page);
    }

    private long count(String where, Object... args) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM indent_master i WHERE " + where, Long.class, args);
    }

    // ---- scope per role

    @Test
    void eachRoleSeesOnlyItsScope() {
        draft(employee1());
        draft(employee2());
        long all = count("TRUE");

        assertThat(queries.list(admin(), page(1)).total()).isEqualTo(all);
        assertThat(queries.list(purchase(), page(1)).total()).isEqualTo(all);
        assertThat(queries.list(store(), page(1)).total()).isEqualTo(all);
        assertThat(queries.list(employee1(), page(1)).total())
                .isEqualTo(count("LOWER(i.created_by) = 'amit.patil@ex.com'"));
        assertThat(queries.list(employee2(), page(1)).total())
                .isEqualTo(count("LOWER(i.created_by) = 'neha.kulkarni@ex.com'"));

        Long production = departmentId("PRODUCTION");
        assertThat(queries.list(head(), page(1)).total())
                .isEqualTo(count(
                        "i.department_id = ? OR EXISTS (SELECT 1 FROM indent_details_master d WHERE d.indent_id = i.id AND d.department_id = ?)",
                        production,
                        production));
    }

    @Test
    void aDepartmentHeadAlsoSeesAnIndentWhereOnlyALineBelongsToTheirDepartment() {
        Item item = nextItem();
        CreateLineRequest productionLine =
                new CreateLineRequest(item.getId(), departmentId("PRODUCTION"), null, "1", item.getUnit(), TODAY);
        CreateIndentRequest maintenanceHeader =
                new CreateIndentRequest(typeId(), departmentId("MAINTENANCE"), null, false, List.of(productionLine));
        IndentDetailResponse created = commands.create(employee2(), maintenanceHeader);

        assertThat(created.department().code()).isEqualTo("MAINTENANCE");
        Set<String> seenByHead = numbers(
                queries.list(head(), query(created.indentNumber(), null, null, null, null, null, null, null, 1)));
        assertThat(seenByHead).containsExactly(created.indentNumber());
    }

    private static Set<String> numbers(IndentPageResponse page) {
        Set<String> numbers = new HashSet<>();
        page.items().forEach(i -> numbers.add(i.indentNumber()));
        return numbers;
    }

    // ---- filters

    @Test
    void filtersCombineWithAnd() {
        draft(employee1());
        commands.create(employee1(), request(true, line(nextItem())));
        Long type = typeId();
        Long production = departmentId("PRODUCTION");

        assertThat(queries.list(admin(), query(null, type, null, null, null, null, null, null, 1))
                        .total())
                .isEqualTo(count("i.indent_type_id = ?", type));
        assertThat(queries.list(
                                admin(),
                                query(null, null, production, IndentStatus.SUBMITTED, null, null, null, null, 1))
                        .total())
                .isEqualTo(count(
                        "i.status = 'SUBMITTED' AND (i.department_id = ? OR EXISTS (SELECT 1 FROM indent_details_master d WHERE d.indent_id = i.id AND d.department_id = ?))",
                        production,
                        production));
        assertThat(queries.list(admin(), query(null, null, null, null, "AMIT.PATIL@ex.com", null, null, null, 1))
                        .total())
                .isEqualTo(count("LOWER(i.created_by) = 'amit.patil@ex.com'"));
        assertThat(queries.list(
                                admin(),
                                query(
                                        null,
                                        type,
                                        production,
                                        IndentStatus.DRAFT,
                                        "amit.patil@ex.com",
                                        TODAY,
                                        null,
                                        null,
                                        1))
                        .total())
                .isEqualTo(count(
                        "i.indent_type_id = ? AND i.status = 'DRAFT' AND LOWER(i.created_by) = 'amit.patil@ex.com' AND i.indent_date = ? AND (i.department_id = ? OR EXISTS (SELECT 1 FROM indent_details_master d WHERE d.indent_id = i.id AND d.department_id = ?))",
                        type,
                        TODAY,
                        production,
                        production));
    }

    @Test
    void singleDateAndInclusiveRangeAreDifferentFilters() {
        draft(employee1());
        LocalDate from = LocalDate.of(2026, 9, 1);
        LocalDate to = LocalDate.of(2026, 9, 24);

        assertThat(queries.list(admin(), query(null, null, null, null, null, TODAY, null, null, 1))
                        .total())
                .isEqualTo(count("i.indent_date = ?", TODAY));
        assertThat(queries.list(admin(), query(null, null, null, null, null, null, from, to, 1))
                        .total())
                .isEqualTo(count("i.indent_date >= ? AND i.indent_date <= ?", from, to));
        assertThat(queries.list(admin(), query(null, null, null, null, null, null, TODAY, null, 1))
                        .total())
                .isEqualTo(count("i.indent_date >= ?", TODAY));
        assertThat(queries.list(admin(), query(null, null, null, null, null, null, null, TODAY, 1))
                        .total())
                .isEqualTo(count("i.indent_date <= ?", TODAY));
    }

    @Test
    void invalidDatesAreRejected() {
        assertFieldError(
                () -> queries.list(admin(), query(null, null, null, null, null, null, TODAY, TODAY.minusDays(1), 1)),
                ErrorCode.VALIDATION_FAILED,
                "dateTo",
                "The 'to' date must not be before the 'from' date.");
        assertFieldError(
                () -> queries.list(admin(), query(null, null, null, null, null, TODAY.plusDays(1), null, null, 1)),
                ErrorCode.VALIDATION_FAILED,
                "date",
                "Indent creation date cannot be in the future.");
        assertFieldError(
                () -> queries.list(admin(), query("x".repeat(31), null, null, null, null, null, null, null, 1)),
                ErrorCode.VALIDATION_FAILED,
                "search",
                "Search is too long.");
        assertFieldError(
                () -> queries.list(admin(), page(0)), ErrorCode.VALIDATION_FAILED, "page", "Page is not valid.");
    }

    // ---- search

    @Test
    void searchIsPartialCaseInsensitiveAndAnExactMatchComesFirst() {
        IndentDetailResponse target = draft(employee1());
        String number = target.indentNumber();
        String suffix = number.substring(number.length() - 4);

        IndentPageResponse exact = queries.list(admin(), query(number, null, null, null, null, null, null, null, 1));
        assertThat(exact.items())
                .extracting(IndentSummaryResponse::indentNumber)
                .containsExactly(number);

        IndentPageResponse partial =
                queries.list(admin(), query(suffix.toLowerCase(), null, null, null, null, null, null, null, 1));
        assertThat(partial.total()).isEqualTo(count("LOWER(i.indent_number) LIKE ?", "%" + suffix.toLowerCase() + "%"));
        assertThat(numbers(partial)).contains(number);

        IndentPageResponse lower =
                queries.list(admin(), query(number.toLowerCase(), null, null, null, null, null, null, null, 1));
        assertThat(numbers(lower)).containsExactly(number);
    }

    @Test
    void exactMatchIsFirstOnPageOneAndNotRepeatedLaterWithCorrectTotals() {
        // Create enough indents that "IND-20261209-000" style partial matches exceed one page.
        for (int i = 0; i < 12; i++) {
            draft(employee1());
        }
        String exactNumber = draft(employee1()).indentNumber();
        // An older number that is also a partial match of itself plus others: search the exact number prefix.
        String prefix = "IND-20261209-";
        long partialTotal = count("LOWER(i.indent_number) LIKE ?", "%" + prefix.toLowerCase() + "%");
        assertThat(partialTotal).isGreaterThan(IndentListQuery.PAGE_SIZE);

        // Searching for the exact number alone: one row.
        assertThat(queries.list(admin(), query(exactNumber, null, null, null, null, null, null, null, 1))
                        .total())
                .isEqualTo(1);

        // With the prefix there is no exact match: plain ordering, newest first, total is the partial count.
        IndentPageResponse first = queries.list(admin(), query(prefix, null, null, null, null, null, null, null, 1));
        IndentPageResponse second = queries.list(admin(), query(prefix, null, null, null, null, null, null, null, 2));
        assertThat(first.total()).isEqualTo(partialTotal);
        assertThat(first.items()).hasSize(IndentListQuery.PAGE_SIZE);
        assertThat(numbers(first)).doesNotContainAnyElementsOf(numbers(second));
        assertThat(first.items().getFirst().indentNumber()).isEqualTo(exactNumber); // newest id first
    }

    @Test
    void anExactMatchShiftsThePagingByOne() {
        // The exact number is the OLDEST row; 11 newer numbers contain it. Without exact-first it would be last.
        String term = "SHIFT-0001";
        insertIndent(term, LocalDate.of(2020, 1, 1));
        for (int i = 1; i <= 11; i++) {
            insertIndent(term + "-X" + i, LocalDate.of(2020, 2, i));
        }
        var page1 = queries.list(admin(), query(term, null, null, null, null, null, null, null, 1));
        var page2 = queries.list(admin(), query(term, null, null, null, null, null, null, null, 2));
        var page3 = queries.list(admin(), query(term, null, null, null, null, null, null, null, 3));

        assertThat(page1.total()).isEqualTo(12);
        assertThat(page1.items()).hasSize(10);
        assertThat(page1.items().getFirst().indentNumber()).isEqualTo(term);
        // The rest follow newest first, and the exact row is not listed again.
        assertThat(page1.items().get(1).indentNumber()).isEqualTo(term + "-X11");
        assertThat(page2.items()).hasSize(2);
        assertThat(numbers(page2)).doesNotContain(term);
        assertThat(numbers(page1)).doesNotContainAnyElementsOf(numbers(page2));
        assertThat(page3.items()).isEmpty();
        assertThat(page3.total()).isEqualTo(12);
    }

    private void insertIndent(String number, LocalDate date) {
        jdbc.update(
                "INSERT INTO indent_master (indent_number, indent_type_id, indent_date, indent_time, department_id, created_by, status, created_at, updated_at) VALUES (?, ?, ?, '10:00:00', ?, 'amit.patil@ex.com', 'DRAFT', now(), now())",
                number,
                typeId(),
                date,
                departmentId("PRODUCTION"));
    }

    @Test
    void percentAndUnderscoreMatchLiterally() {
        draft(employee1());
        assertThat(queries.list(admin(), query("%", null, null, null, null, null, null, null, 1))
                        .total())
                .isZero();
        assertThat(queries.list(admin(), query("_", null, null, null, null, null, null, null, 1))
                        .total())
                .isZero();
        assertThat(queries.list(admin(), query("\\", null, null, null, null, null, null, null, 1))
                        .total())
                .isZero();
        assertThat(queries.list(admin(), query("IND-2026_", null, null, null, null, null, null, null, 1))
                        .total())
                .isZero();
    }

    // ---- paging

    @Test
    void pagesHaveTenRowsNewestFirstAndAnOutOfRangePageIsEmpty() {
        for (int i = 0; i < 11; i++) {
            draft(employee1());
        }
        long total = count("TRUE");
        IndentPageResponse first = queries.list(admin(), page(1));
        assertThat(first.items()).hasSize(10);
        assertThat(first.total()).isEqualTo(total);
        assertThat(first.pageSize()).isEqualTo(10);

        List<LocalDate> dates =
                first.items().stream().map(IndentSummaryResponse::indentDate).toList();
        assertThat(dates).isSortedAccordingTo(java.util.Comparator.reverseOrder());

        long pages = (total + 9) / 10;
        IndentPageResponse last = queries.list(admin(), page((int) pages));
        assertThat(last.items()).hasSize((int) (total - (pages - 1) * 10));
        IndentPageResponse beyond = queries.list(admin(), page((int) pages + 1));
        assertThat(beyond.items()).isEmpty();
        assertThat(beyond.total()).isEqualTo(total);
    }

    @Test
    void theChosenPageSizeIsUsed() {
        for (int i = 1; i <= 25; i++) {
            insertIndent("SIZE-" + i, LocalDate.of(2021, 3, i));
        }

        IndentPageResponse twenty = queries.list(admin(), sized("SIZE-", 1, 20));
        assertThat(twenty.pageSize()).isEqualTo(20);
        assertThat(twenty.items()).hasSize(20);
        assertThat(twenty.total()).isEqualTo(25);
        assertThat(queries.list(admin(), sized("SIZE-", 2, 20)).items()).hasSize(5);

        IndentPageResponse fifty = queries.list(admin(), sized("SIZE-", 1, 50));
        assertThat(fifty.pageSize()).isEqualTo(50);
        assertThat(fifty.items()).hasSize(25);
        jdbc.update("DELETE FROM indent_master WHERE indent_number LIKE 'SIZE-%'");
    }

    @Test
    void anExactMatchIsStillFirstWithALargerPage() {
        String term = "WIDE-0001";
        insertIndent(term, LocalDate.of(2019, 1, 1));
        for (int i = 1; i <= 21; i++) {
            insertIndent(term + "-X" + i, LocalDate.of(2019, 2, i));
        }

        IndentPageResponse first = queries.list(admin(), sized(term, 1, 20));
        IndentPageResponse second = queries.list(admin(), sized(term, 2, 20));

        assertThat(first.items()).hasSize(20);
        assertThat(first.items().getFirst().indentNumber()).isEqualTo(term);
        assertThat(second.items()).hasSize(2);
        assertThat(numbers(first)).doesNotContainAnyElementsOf(numbers(second));
        jdbc.update("DELETE FROM indent_master WHERE indent_number LIKE 'WIDE-%'");
    }

    @Test
    void aPageSizeOutsideTheChoicesIsRejected() {
        for (int size : new int[] {0, 11, 100}) {
            assertFieldError(
                    () -> queries.list(admin(), sized(null, 1, size)),
                    ErrorCode.VALIDATION_FAILED,
                    "size",
                    "Page size must be 10, 20 or 50.");
        }
    }

    @Test
    void summariesCarryPermissionsAndCounts() {
        IndentDetailResponse created = draftWithLines(employee1(), 2);
        IndentSummaryResponse summary = queries.list(
                        employee1(), query(created.indentNumber(), null, null, null, null, null, null, null, 1))
                .items()
                .getFirst();
        assertThat(summary.itemCount()).isEqualTo(2);
        assertThat(summary.permissions().canEdit()).isTrue();
        assertThat(summary.createdBy().name()).isEqualTo("Amit Patil");

        IndentSummaryResponse asStore = queries.list(
                        store(), query(created.indentNumber(), null, null, null, null, null, null, null, 1))
                .items()
                .getFirst();
        assertThat(asStore.permissions().canEdit()).isFalse();
        assertThat(asStore.permissions().canPrint()).isTrue();
    }

    // ---- creators

    @Test
    void creatorsAreDistinctScopedAndSortedByName() {
        draft(employee1());
        draft(employee1());
        draft(employee2());

        var asAdmin = queries.creators(admin()).creators();
        assertThat(asAdmin).extracting("id").doesNotHaveDuplicates();
        assertThat(asAdmin.stream().map(c -> c.name()).toList()).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
        assertThat(asAdmin).extracting("id").contains("amit.patil@ex.com", "neha.kulkarni@ex.com");

        assertThat(queries.creators(employee1()).creators()).extracting("id").containsExactly("amit.patil@ex.com");
        assertThat(queries.creators(employee2()).creators()).extracting("id").containsExactly("neha.kulkarni@ex.com");
    }

    @Test
    void aCreatorWithoutAUserShowsAsTheEmail() {
        jdbc.update(
                "INSERT INTO indent_master (indent_number, indent_type_id, indent_date, indent_time, department_id, created_by, status, created_at, updated_at) VALUES ('IND-GHOST-0001', ?, ?, '10:00:00', ?, 'ghost@ex.com', 'DRAFT', now(), now())",
                typeId(),
                TODAY,
                departmentId("PRODUCTION"));
        assertThat(queries.creators(admin()).creators()).anySatisfy(c -> {
            assertThat(c.id()).isEqualTo("ghost@ex.com");
            assertThat(c.name()).isEqualTo("ghost@ex.com");
        });
        jdbc.update("DELETE FROM indent_master WHERE indent_number = 'IND-GHOST-0001'");
    }
}
