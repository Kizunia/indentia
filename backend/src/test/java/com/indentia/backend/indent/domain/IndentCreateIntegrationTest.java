package com.indentia.backend.indent.domain;

import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.CreateIndentRequest;
import com.indentia.backend.indent.dto.CreateLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.entity.Item;

import static org.assertj.core.api.Assertions.assertThat;

/** Create (domain rules: create transaction) and numbering. */
class IndentCreateIntegrationTest extends DomainIntegrationTest {

    // ---- the happy path and what the server decides

    @Test
    void createsADraftAndTheServerSetsNumberDateTimeCreatorAndStatus() {
        Item item = nextItem();
        IndentDetailResponse created =
                commands.create(employee1(), request(false, line(item, "12.5", TODAY.plusDays(2))));

        assertThat(created.indentNumber()).matches("IND-20261209-\\d{4}");
        assertThat(created.status().code()).isEqualTo("DRAFT");
        assertThat(created.status().isEditable()).isTrue();
        assertThat(created.indentDate()).isEqualTo(TODAY);
        assertThat(created.indentTime()).isEqualTo(LocalTime.of(15, 30));
        assertThat(created.createdBy().id()).isEqualTo("amit.patil@ex.com");
        assertThat(created.createdBy().name()).isEqualTo("Amit Patil");
        assertThat(created.submittedAt()).isNull();
        assertThat(created.version()).matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{6}Z");
        assertThat(created.permissions().canEdit()).isTrue();
        assertThat(created.permissions().canSubmit()).isTrue();
        assertThat(created.permissions().canDelete()).isTrue();

        assertThat(created.items()).hasSize(1);
        var line = created.items().getFirst();
        assertThat(line.lineNumber()).isEqualTo(1);
        assertThat(line.itemCode()).isEqualTo(item.getItemCode());
        assertThat(line.itemName()).isEqualTo(item.getItemName());
        assertThat(line.requiredQuantity()).isEqualTo("12.500");
        assertThat(line.department().code()).isEqualTo("PRODUCTION");
        assertThat(line.stockCheckedAt()).isNull();
    }

    @Test
    void createWithSubmitMakesItSubmittedInOneStep() {
        IndentDetailResponse created = commands.create(employee1(), request(true, line(nextItem())));

        assertThat(created.status().code()).isEqualTo("SUBMITTED");
        assertThat(created.status().isEditable()).isFalse();
        assertThat(created.submittedAt()).isNotNull();
        assertThat(created.permissions().canEdit()).isFalse();
        assertThat(created.permissions().canSubmit()).isFalse();
    }

    @Test
    void purchaseEmployeeCannotCreate() {
        assertFails(() -> commands.create(purchase(), request(false, line(nextItem()))), ErrorCode.FORBIDDEN);
    }

    @Test
    void createWithSubmitNeedsTheSubmitPermissionOnTheNewIndent() {
        // A department head may create for any department but only submit inside their own.
        CreateIndentRequest otherDepartment =
                new CreateIndentRequest(typeId(), departmentId("MAINTENANCE"), null, true, List.of(line(nextItem())));
        assertFails(() -> commands.create(head(), otherDepartment), ErrorCode.FORBIDDEN);

        CreateIndentRequest ownDepartment = request(true, line(nextItem()));
        assertThat(commands.create(head(), ownDepartment).status().code()).isEqualTo("SUBMITTED");
    }

    @Test
    void dateAndTimeFollowTheBusinessZoneNearMidnight() {
        // 2026-12-09T20:00Z is 01:30 on 2026-12-10 in Asia/Kolkata.
        clock.set(Instant.parse("2026-12-09T20:00:00Z"));
        IndentDetailResponse created =
                commands.create(employee1(), request(false, line(nextItem(), "1", TODAY.plusDays(5))));

        assertThat(created.indentDate()).isEqualTo(TODAY.plusDays(1));
        assertThat(created.indentTime()).isEqualTo(LocalTime.of(1, 30));
        assertThat(created.indentNumber()).startsWith("IND-20261210-");
    }

    @Test
    void stockSnapshotIsReadByTheServerAndStockMasterIsNeverWritten() {
        Item item = nextItem();
        setStock(item, "7.250");

        IndentDetailResponse created = commands.create(employee1(), request(true, line(item, "99", TODAY)));

        assertThat(created.items().getFirst().currentStock()).isEqualTo("7.250");
        assertThat(stockOf(item)).isEqualByComparingTo("7.250"); // BR-04
    }

    @Test
    void anItemWithoutAStockRowIsSnapshottedAsZero() {
        Item item = nextItem();
        jdbc.update("DELETE FROM stock_master WHERE item_code = ?", item.getItemCode());

        IndentDetailResponse created = commands.create(employee1(), request(false, line(item)));

        assertThat(created.items().getFirst().currentStock()).isEqualTo("0.000");
    }

    @Test
    void remarkIsCleanedAndAnEmptyRemarkBecomesNull() {
        CreateIndentRequest withRemark = new CreateIndentRequest(
                typeId(), departmentId("PRODUCTION"), "  Urgent\u0007 job  ", false, List.of(line(nextItem())));
        assertThat(commands.create(employee1(), withRemark).remark()).isEqualTo("Urgent job");

        CreateIndentRequest blank =
                new CreateIndentRequest(typeId(), departmentId("PRODUCTION"), "   ", false, List.of(line(nextItem())));
        assertThat(commands.create(employee1(), blank).remark()).isNull();
    }

    @Test
    void aLineMayNameItsOwnDepartment() {
        Item item = nextItem();
        CreateLineRequest other =
                new CreateLineRequest(item.getId(), departmentId("MAINTENANCE"), null, "1", item.getUnit(), TODAY);
        IndentDetailResponse created = commands.create(employee1(), request(false, other));

        assertThat(created.department().code()).isEqualTo("PRODUCTION");
        assertThat(created.items().getFirst().department().code()).isEqualTo("MAINTENANCE");
    }

    // ---- validation

    @Test
    void noItemsIsIndentEmpty() {
        assertFails(
                () -> commands.create(
                        employee1(),
                        new CreateIndentRequest(typeId(), departmentId("PRODUCTION"), null, false, List.of())),
                ErrorCode.INDENT_EMPTY);
        assertFails(
                () -> commands.create(
                        employee1(), new CreateIndentRequest(typeId(), departmentId("PRODUCTION"), null, false, null)),
                ErrorCode.INDENT_EMPTY);
    }

    @Test
    void unknownOrInactiveMastersAreReportedOnTheirField() {
        Item item = nextItem();
        assertFieldError(
                () -> commands.create(
                        employee1(),
                        new CreateIndentRequest(
                                999_999L, departmentId("PRODUCTION"), null, false, List.of(line(item)))),
                ErrorCode.VALIDATION_FAILED,
                "indentTypeId",
                "Select a valid indent type.");
        assertFieldError(
                () -> commands.create(
                        employee1(), new CreateIndentRequest(typeId(), 999_999L, null, false, List.of(line(item)))),
                ErrorCode.VALIDATION_FAILED,
                "departmentId",
                "Select a valid department.");
        assertFieldError(
                () -> commands.create(
                        employee1(),
                        request(false, new CreateLineRequest(999_999L, null, null, "1", item.getUnit(), TODAY))),
                ErrorCode.VALIDATION_FAILED,
                "items.0.itemId",
                "Select a valid item.");
        assertFieldError(
                () -> commands.create(
                        employee1(),
                        request(
                                false,
                                new CreateLineRequest(item.getId(), 999_999L, null, "1", item.getUnit(), TODAY))),
                ErrorCode.VALIDATION_FAILED,
                "items.0.departmentId",
                "Select a valid department.");
        assertFieldError(
                () -> commands.create(
                        employee1(),
                        request(false, new CreateLineRequest(item.getId(), null, null, "1", "NOT-A-UNIT", TODAY))),
                ErrorCode.VALIDATION_FAILED,
                "items.0.unit",
                "Select a valid unit.");
    }

    @Test
    void inactiveReferencesAreRejected() {
        Item item = nextItem();
        jdbc.update("UPDATE item_master SET is_active = FALSE WHERE id = ?", item.getId());
        try {
            assertFieldError(
                    () -> commands.create(employee1(), request(false, line(item))),
                    ErrorCode.VALIDATION_FAILED,
                    "items.0.itemId",
                    "Select a valid item.");
        } finally {
            jdbc.update("UPDATE item_master SET is_active = TRUE WHERE id = ?", item.getId());
        }
    }

    @Test
    void quantityMustBePositiveWithAtMostThreeDecimals() {
        String message = "Enter a quantity greater than 0 (up to 3 decimal places).";
        for (String bad : List.of("0", "0.000", "-1", "1.2345", "abc", "", "1234567890123", "1,5")) {
            assertFieldError(
                    () -> commands.create(employee1(), request(false, line(nextItem(), bad, TODAY))),
                    ErrorCode.VALIDATION_FAILED,
                    "items.0.requiredQuantity",
                    message);
        }
        for (String good : List.of("1", "0.001", "999999999999", "12.5", "0.5")) {
            assertThat(commands.create(employee1(), request(false, line(nextItem(), good, TODAY)))
                            .indentNumber())
                    .isNotNull();
        }
    }

    @Test
    void requiredDateCannotBeBeforeTheIndentDate() {
        assertFieldError(
                () -> commands.create(
                        employee1(), request(false, line(nextItem()), line(nextItem(), "1", TODAY.minusDays(1)))),
                ErrorCode.VALIDATION_FAILED,
                "items.1.requiredDate",
                "Required date cannot be before the indent date.");
        // The indent date itself is allowed.
        assertThat(commands.create(employee1(), request(false, line(nextItem(), "1", TODAY)))
                        .indentNumber())
                .isNotNull();
    }

    @Test
    void theSameItemTwiceIsADuplicate() {
        Item item = nextItem();
        assertFieldError(
                () -> commands.create(employee1(), request(false, line(item), line(item))),
                ErrorCode.DUPLICATE_ITEM,
                "items.1.itemId",
                "This item is already in the indent.");
    }

    // ---- numbering

    @Test
    void parallelCreatesGetDistinctConsecutiveNumbers() throws Exception {
        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                CreateIndentRequest request = request(false, line(nextItem()));
                tasks.add(() -> commands.create(employee1(), request).indentNumber());
            }
            Set<Long> sequence = new HashSet<>();
            for (Future<String> future : pool.invokeAll(tasks)) {
                String number = future.get();
                sequence.add(Long.parseLong(number.substring(number.lastIndexOf('-') + 1)));
            }
            assertThat(sequence).hasSize(threads);
            long min = sequence.stream().min(Long::compare).orElseThrow();
            assertThat(sequence)
                    .containsExactlyInAnyOrderElementsOf(java.util.stream.LongStream.range(min, min + threads)
                            .boxed()
                            .toList());
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void aFailedCreateConsumesNoNumber() {
        String before = queries.expectedNumber(employee1()).expectedNumber();
        // The master check fails inside the transaction, after the counter could have been touched.
        assertFails(
                () -> commands.create(
                        employee1(),
                        new CreateIndentRequest(typeId(), 999_999L, null, false, List.of(line(nextItem())))),
                ErrorCode.VALIDATION_FAILED);
        assertThat(queries.expectedNumber(employee1()).expectedNumber()).isEqualTo(before);

        String next =
                commands.create(employee1(), request(false, line(nextItem()))).indentNumber();
        assertThat(next).isEqualTo(before);
    }

    @Test
    void thePreviewIsLastPlusOneAndReservesNothing() {
        var first = queries.expectedNumber(employee1());
        var second = queries.expectedNumber(employee1());
        assertThat(second.expectedNumber()).isEqualTo(first.expectedNumber());
        assertThat(first.indentDate()).isEqualTo(TODAY);
        assertThat(first.indentTime()).isEqualTo(LocalTime.of(15, 30));

        String created =
                commands.create(employee1(), request(false, line(nextItem()))).indentNumber();
        assertThat(created).isEqualTo(first.expectedNumber());
        assertThat(queries.expectedNumber(employee1()).expectedNumber()).isNotEqualTo(created);
    }

    @Test
    void theNumberOfADeletedDraftIsNeverReused() {
        IndentDetailResponse draft = draft(employee1());
        commands.delete(employee1(), draft.indentNumber(), draft.version());
        String next =
                commands.create(employee1(), request(false, line(nextItem()))).indentNumber();
        assertThat(next).isNotEqualTo(draft.indentNumber());
    }

    @Test
    void storeAndPurchaseCanReadButNotWrite() {
        IndentDetailResponse draft = draft(employee1());
        assertThat(queries.get(store(), draft.indentNumber()).indentNumber()).isEqualTo(draft.indentNumber());
        assertThat(queries.get(store(), draft.indentNumber()).permissions().canEdit())
                .isFalse();
    }
}
