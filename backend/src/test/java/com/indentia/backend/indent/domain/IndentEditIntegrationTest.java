package com.indentia.backend.indent.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.AddLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.UpdateLineRequest;
import com.indentia.backend.indent.dto.UpdateRemarkRequest;
import com.indentia.backend.indent.entity.Item;

import static org.assertj.core.api.Assertions.assertThat;

/** Edits of a Draft, submit and delete (domain rules: write order, submit, add line). */
class IndentEditIntegrationTest extends DomainIntegrationTest {

    private static UpdateLineRequest patch(
            String version, String purpose, String quantity, LocalDate date, String unit, Long department) {
        return new UpdateLineRequest(version, purpose, quantity, date, unit, department);
    }

    // ---- remark

    @Test
    void remarkCanBeChangedAndCleared() {
        IndentDetailResponse draft = draft(employee1());
        IndentDetailResponse changed = commands.updateRemark(
                employee1(), draft.indentNumber(), new UpdateRemarkRequest(draft.version(), " New remark "));
        assertThat(changed.remark()).isEqualTo("New remark");
        assertThat(changed.version()).isNotEqualTo(draft.version());

        IndentDetailResponse cleared = commands.updateRemark(
                employee1(), draft.indentNumber(), new UpdateRemarkRequest(changed.version(), ""));
        assertThat(cleared.remark()).isNull();
    }

    @Test
    void everyWriteChangesTheVersionEvenWithinOneClockTick() {
        IndentDetailResponse draft = draft(employee1());
        String v1 = commands.updateRemark(
                        employee1(), draft.indentNumber(), new UpdateRemarkRequest(draft.version(), "a"))
                .version();
        String v2 = commands.updateRemark(employee1(), draft.indentNumber(), new UpdateRemarkRequest(v1, "b"))
                .version();
        assertThat(List.of(draft.version(), v1, v2)).doesNotHaveDuplicates();
        assertThat(Instant.parse(v2)).isAfter(Instant.parse(v1));
    }

    // ---- lines

    @Test
    void eachLineFieldCanBePatched() {
        IndentDetailResponse draft = draftWithLines(employee1(), 2);
        Long lineId = draft.items().getFirst().id();
        String unit = draft.items().getFirst().unit();
        String otherUnit = commands.updateLine(
                        employee1(),
                        draft.indentNumber(),
                        lineId,
                        patch(draft.version(), "Changed", null, null, null, null))
                .items()
                .getFirst()
                .unit();
        assertThat(otherUnit).isEqualTo(unit);

        IndentDetailResponse current = queries.get(employee1(), draft.indentNumber());
        current = commands.updateLine(
                employee1(), draft.indentNumber(), lineId, patch(current.version(), null, "7.25", null, null, null));
        assertThat(current.items().getFirst().requiredQuantity()).isEqualTo("7.250");
        assertThat(current.items().getFirst().purpose()).isEqualTo("Changed");

        current = commands.updateLine(
                employee1(),
                draft.indentNumber(),
                lineId,
                patch(current.version(), null, null, TODAY.plusDays(9), null, null));
        assertThat(current.items().getFirst().requiredDate()).isEqualTo(TODAY.plusDays(9));

        current = commands.updateLine(
                employee1(),
                draft.indentNumber(),
                lineId,
                patch(current.version(), null, null, null, null, departmentId("MAINTENANCE")));
        assertThat(current.items().getFirst().department().code()).isEqualTo("MAINTENANCE");

        String anyUnit = items.findAllByActiveTrueOrderByItemNameAsc().stream()
                .map(Item::getUnit)
                .filter(u -> !u.equals(unit))
                .findFirst()
                .orElse(unit);
        current = commands.updateLine(
                employee1(), draft.indentNumber(), lineId, patch(current.version(), null, null, null, anyUnit, null));
        assertThat(current.items().getFirst().unit()).isEqualTo(anyUnit);
        // The item and its snapshots never change.
        assertThat(current.items().getFirst().itemCode())
                .isEqualTo(draft.items().getFirst().itemCode());
        assertThat(current.items().get(1).purpose())
                .isEqualTo(draft.items().get(1).purpose());
    }

    @Test
    void aPatchNeedsAtLeastOneField() {
        IndentDetailResponse draft = draft(employee1());
        assertFieldError(
                () -> commands.updateLine(
                        employee1(),
                        draft.indentNumber(),
                        draft.items().getFirst().id(),
                        patch(draft.version(), null, null, null, null, null)),
                ErrorCode.VALIDATION_FAILED,
                "purpose",
                "Provide at least one field to change.");
    }

    @Test
    void aPatchedRequiredDateCannotBeBeforeTheIndentDate() {
        IndentDetailResponse draft = draft(employee1());
        assertFieldError(
                () -> commands.updateLine(
                        employee1(),
                        draft.indentNumber(),
                        draft.items().getFirst().id(),
                        patch(draft.version(), null, null, TODAY.minusDays(1), null, null)),
                ErrorCode.VALIDATION_FAILED,
                "requiredDate",
                "Required date cannot be before the indent date.");
    }

    @Test
    void aLineOfAnotherIndentIsNotFound() {
        IndentDetailResponse a = draft(employee1());
        IndentDetailResponse b = draft(employee1());
        assertFails(
                () -> commands.updateLine(
                        employee1(),
                        a.indentNumber(),
                        b.items().getFirst().id(),
                        patch(a.version(), "x", null, null, null, null)),
                ErrorCode.NOT_FOUND);
    }

    @Test
    void aLineCanBeAddedWithTheDuplicateAndDateChecks() {
        IndentDetailResponse draft = draft(employee1());
        Item existing =
                items.findByItemCode(draft.items().getFirst().itemCode()).orElseThrow();
        assertFieldError(
                () -> commands.addLine(
                        employee1(), draft.indentNumber(), new AddLineRequest(draft.version(), line(existing))),
                ErrorCode.DUPLICATE_ITEM,
                "line.itemId",
                "This item is already in the indent.");
        assertFieldError(
                () -> commands.addLine(
                        employee1(),
                        draft.indentNumber(),
                        new AddLineRequest(draft.version(), line(nextItem(), "1", TODAY.minusDays(1)))),
                ErrorCode.VALIDATION_FAILED,
                "line.requiredDate",
                "Required date cannot be before the indent date.");

        Item fresh = nextItem();
        setStock(fresh, "3.000");
        IndentDetailResponse added =
                commands.addLine(employee1(), draft.indentNumber(), new AddLineRequest(draft.version(), line(fresh)));
        assertThat(added.items()).hasSize(2);
        assertThat(added.items().get(1).lineNumber()).isEqualTo(2);
        assertThat(added.items().get(1).currentStock()).isEqualTo("3.000");
        assertThat(added.itemCount()).isEqualTo(2);
        assertThat(added.version()).isNotEqualTo(draft.version());
    }

    @Test
    void deletingALineRenumbersAndTheLastLineIsProtected() {
        IndentDetailResponse draft = draftWithLines(employee1(), 3);
        Long first = draft.items().getFirst().id();
        IndentDetailResponse after = commands.deleteLine(employee1(), draft.indentNumber(), first, draft.version());
        assertThat(after.items()).extracting("lineNumber").containsExactly(1, 2);
        assertThat(after.items()).extracting("id").doesNotContain(first);

        IndentDetailResponse one = commands.deleteLine(
                employee1(), draft.indentNumber(), after.items().getFirst().id(), after.version());
        assertThat(one.items()).hasSize(1);
        assertFails(
                () -> commands.deleteLine(
                        employee1(),
                        draft.indentNumber(),
                        one.items().getFirst().id(),
                        one.version()),
                ErrorCode.INDENT_EMPTY);
        assertThat(queries.get(employee1(), draft.indentNumber()).items()).hasSize(1);
    }

    // ---- locking and status

    @Test
    void aStaleVersionIsAConflict() {
        IndentDetailResponse draft = draft(employee1());
        commands.updateRemark(employee1(), draft.indentNumber(), new UpdateRemarkRequest(draft.version(), "first"));
        assertFails(
                () -> commands.updateRemark(
                        employee1(), draft.indentNumber(), new UpdateRemarkRequest(draft.version(), "second")),
                ErrorCode.VERSION_CONFLICT);
        assertFails(
                () -> commands.submit(employee1(), draft.indentNumber(), draft.version()), ErrorCode.VERSION_CONFLICT);
        assertFails(
                () -> commands.delete(employee1(), draft.indentNumber(), draft.version()), ErrorCode.VERSION_CONFLICT);
        assertFails(
                () -> commands.deleteLine(
                        employee1(),
                        draft.indentNumber(),
                        draft.items().getFirst().id(),
                        draft.version()),
                ErrorCode.VERSION_CONFLICT);
    }

    @Test
    void everyWriteOnASubmittedIndentIsNotEditableEvenForAdminAndEvenWithAStaleVersion() {
        IndentDetailResponse submitted = commands.create(employee1(), request(true, line(nextItem())));
        Long lineId = submitted.items().getFirst().id();
        String number = submitted.indentNumber();
        String stale = "2000-01-01T00:00:00.000000Z";

        for (var user : List.of(employee1(), admin())) {
            assertFails(
                    () -> commands.updateRemark(user, number, new UpdateRemarkRequest(submitted.version(), "x")),
                    ErrorCode.NOT_EDITABLE);
            assertFails(
                    () -> commands.updateRemark(user, number, new UpdateRemarkRequest(stale, "x")),
                    ErrorCode.NOT_EDITABLE);
            assertFails(
                    () -> commands.addLine(user, number, new AddLineRequest(stale, line(nextItem()))),
                    ErrorCode.NOT_EDITABLE);
            assertFails(
                    () -> commands.updateLine(user, number, lineId, patch(stale, "x", null, null, null, null)),
                    ErrorCode.NOT_EDITABLE);
            assertFails(() -> commands.deleteLine(user, number, lineId, stale), ErrorCode.NOT_EDITABLE);
            assertFails(() -> commands.submit(user, number, stale), ErrorCode.NOT_EDITABLE);
            assertFails(() -> commands.delete(user, number, stale), ErrorCode.NOT_EDITABLE);
        }
    }

    // ---- permissions

    @Test
    void anotherUsersIndentIsNotFoundForAnEmployeeAndForbiddenWhereViewableButNotEditable() {
        IndentDetailResponse draft = draft(employee1());
        UpdateRemarkRequest request = new UpdateRemarkRequest(draft.version(), "x");

        assertFails(() -> commands.updateRemark(employee2(), draft.indentNumber(), request), ErrorCode.NOT_FOUND);
        assertFails(() -> commands.submit(employee2(), draft.indentNumber(), draft.version()), ErrorCode.NOT_FOUND);
        assertFails(() -> commands.delete(employee2(), draft.indentNumber(), draft.version()), ErrorCode.NOT_FOUND);

        // Store and purchase can view everything but never write.
        assertFails(() -> commands.updateRemark(store(), draft.indentNumber(), request), ErrorCode.FORBIDDEN);
        assertFails(() -> commands.submit(purchase(), draft.indentNumber(), draft.version()), ErrorCode.FORBIDDEN);
        assertFails(() -> commands.delete(store(), draft.indentNumber(), draft.version()), ErrorCode.FORBIDDEN);
    }

    @Test
    void aDepartmentHeadActsOnTheirDepartmentAndAdminOnAll() {
        IndentDetailResponse draft = draft(employee1()); // Production
        assertThat(commands.updateRemark(
                                head(), draft.indentNumber(), new UpdateRemarkRequest(draft.version(), "by head"))
                        .remark())
                .isEqualTo("by head");
        IndentDetailResponse current = queries.get(admin(), draft.indentNumber());
        assertThat(commands.updateRemark(
                                admin(), draft.indentNumber(), new UpdateRemarkRequest(current.version(), "by admin"))
                        .remark())
                .isEqualTo("by admin");

        IndentDetailResponse maintenance = draft(employee2());
        // employee2 is in Maintenance but the helper creates for Production: head (Production) can see it by header.
        assertThat(queries.get(head(), maintenance.indentNumber())).isNotNull();
    }

    @Test
    void unknownIndentNumberIsNotFound() {
        assertFails(() -> queries.get(admin(), "IND-19990101-0001"), ErrorCode.NOT_FOUND);
        assertFails(() -> commands.submit(admin(), "IND-19990101-0001", "x"), ErrorCode.NOT_FOUND);
    }

    // ---- submit

    @Test
    void submitStoresFreshStockOnEveryLineAndNeverWritesStock() {
        Item a = nextItem();
        Item b = nextItem();
        setStock(a, "1.000");
        IndentDetailResponse draft = commands.create(employee1(), request(false, line(a), line(b)));
        assertThat(draft.items().getFirst().currentStock()).isEqualTo("1.000");

        setStock(a, "20.500");
        jdbc.update("DELETE FROM stock_master WHERE item_code = ?", b.getItemCode());
        clock.set(Instant.parse("2026-12-09T11:00:00Z"));
        IndentDetailResponse submitted = commands.submit(employee1(), draft.indentNumber(), draft.version());

        assertThat(submitted.status().code()).isEqualTo("SUBMITTED");
        assertThat(submitted.items().getFirst().currentStock()).isEqualTo("20.500");
        assertThat(submitted.items().get(1).currentStock()).isEqualTo("0.000"); // unknown is stored as 0
        assertThat(submitted.submittedAt()).isEqualTo(Instant.parse("2026-12-09T11:00:00Z"));
        assertThat(submitted.items().getFirst().stockCheckedAt()).isEqualTo(submitted.submittedAt());
        assertThat(stockOf(a)).isEqualByComparingTo("20.500");
    }

    @Test
    void submittingTwiceIsNotEditable() {
        IndentDetailResponse draft = draft(employee1());
        IndentDetailResponse submitted = commands.submit(employee1(), draft.indentNumber(), draft.version());
        assertFails(
                () -> commands.submit(employee1(), draft.indentNumber(), submitted.version()), ErrorCode.NOT_EDITABLE);
    }

    // ---- delete

    @Test
    void deletingADraftRemovesItAndItsLines() {
        IndentDetailResponse draft = draftWithLines(employee1(), 2);
        commands.delete(employee1(), draft.indentNumber(), draft.version());

        assertFails(() -> queries.get(employee1(), draft.indentNumber()), ErrorCode.NOT_FOUND);
        Integer lines = jdbc.queryForObject(
                "SELECT COUNT(*) FROM indent_details_master d JOIN indent_master i ON i.id = d.indent_id WHERE i.indent_number = ?",
                Integer.class,
                draft.indentNumber());
        assertThat(lines).isZero();
    }

    // ---- concurrency

    @Test
    void editAndSubmitRacingLeaveASubmittedIndentWithoutALostUpdate() throws Exception {
        IndentDetailResponse draft = draft(employee1());
        Long lineId = draft.items().getFirst().id();
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> submit = pool.submit(() -> {
                go.await();
                return commands.submit(employee1(), draft.indentNumber(), draft.version());
            });
            Future<?> edit = pool.submit(() -> {
                go.await();
                try {
                    return commands.updateLine(
                            employee1(),
                            draft.indentNumber(),
                            lineId,
                            patch(draft.version(), "Late", "9", null, null, null));
                } catch (AppException expected) {
                    return expected.code();
                }
            });
            go.countDown();
            submit.get();
            Object editResult = edit.get();
            if (editResult instanceof ErrorCode code) {
                assertThat(code).isIn(ErrorCode.NOT_EDITABLE, ErrorCode.VERSION_CONFLICT);
            }
            assertThat(queries.get(employee1(), draft.indentNumber()).status().code())
                    .isEqualTo("SUBMITTED");
        } catch (java.util.concurrent.ExecutionException ex) {
            // The edit may win the lock first; then the submit sees a newer version.
            assertThat(ex.getCause())
                    .isInstanceOfSatisfying(
                            AppException.class, e -> assertThat(e.code()).isEqualTo(ErrorCode.VERSION_CONFLICT));
        } finally {
            pool.shutdown();
        }
    }
}
