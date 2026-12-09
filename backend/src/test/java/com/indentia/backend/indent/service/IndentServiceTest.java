package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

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
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IndentServiceTest {

    @Mock
    private IndentRepository indentRepository;

    @Mock
    private IndentTypeRepository indentTypeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CodeGeneratorService codeGeneratorService;

    @Mock
    private StockService stockService;

    @InjectMocks
    private IndentService indentService;

    private IndentType indentType;
    private Department department;
    private Item item;

    @BeforeEach
    void setUp() {
        indentType = new IndentType("Purchase");
        department = new Department("PROD", "Production");
        item = new Item("ITM-000001", "Bearing", "6205-2RS", "DRW-01", "NOS");

        lenient().when(indentTypeRepository.findById(1L)).thenReturn(Optional.of(indentType));
        lenient().when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        lenient().when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        lenient().when(indentRepository.save(any(Indent.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createDraftIndentCopiesSnapshotsAndDefaultsToDraft() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        when(codeGeneratorService.generateIndentNumber(date)).thenReturn("IND-20261209-0001");
        when(stockService.getCurrentQuantity("ITM-000001")).thenReturn(new BigDecimal("12.500"));

        CreateIndentCommand command = new CreateIndentCommand(
                1L,
                date,
                LocalTime.of(10, 30),
                1L,
                "Yashodhan",
                "Urgent",
                List.of(new IndentDetailInput(1L, 1L, "Line 1", new BigDecimal("2.500"), date.plusDays(3))));

        Indent created = indentService.createDraftIndent(command);

        assertThat(created.getStatus()).isEqualTo(IndentStatus.DRAFT);
        assertThat(created.getIndentNumber()).isEqualTo("IND-20261209-0001");
        assertThat(created.getDetails()).hasSize(1);
        IndentDetail detail = created.getDetails().getFirst();
        assertThat(detail.getItemCode()).isEqualTo("ITM-000001");
        assertThat(detail.getItemName()).isEqualTo("Bearing");
        assertThat(detail.getSpecification()).isEqualTo("6205-2RS");
        assertThat(detail.getDrawingNumber()).isEqualTo("DRW-01");
        assertThat(detail.getUnit()).isEqualTo("NOS");
        assertThat(detail.getCurrentStockAtEntry()).isEqualByComparingTo("12.500");
    }

    @Test
    void createDraftIndentRequiresAtLeastOneDetailPositiveQuantityAndMaxThreeDecimals() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        CreateIndentCommand emptyDetails =
                new CreateIndentCommand(1L, date, LocalTime.NOON, 1L, "User", null, List.of());

        assertThatThrownBy(() -> indentService.createDraftIndent(emptyDetails))
                .isInstanceOf(BusinessRuleException.class);

        CreateIndentCommand zeroQty = new CreateIndentCommand(
                1L,
                date,
                LocalTime.NOON,
                1L,
                "User",
                null,
                List.of(new IndentDetailInput(1L, 1L, "Test", BigDecimal.ZERO, date.plusDays(1))));

        assertThatThrownBy(() -> indentService.createDraftIndent(zeroQty))
                .isInstanceOf(BusinessRuleException.class);

        CreateIndentCommand tooManyDecimals = new CreateIndentCommand(
                1L,
                date,
                LocalTime.NOON,
                1L,
                "User",
                null,
                List.of(new IndentDetailInput(1L, 1L, "Test", new BigDecimal("1.2345"), date.plusDays(1))));

        assertThatThrownBy(() -> indentService.createDraftIndent(tooManyDecimals))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("3 decimal places");
    }

    @Test
    void updateDraftIndentEditsOnlyDetailFieldsIncludingUnitWithoutChangingItem() {
        LocalDate date = LocalDate.of(2026, 12, 9);
        Indent indent = new Indent(
                "IND-20261209-0010", indentType, date, LocalTime.NOON, department, "Original Creator", "Initial");
        IndentDetail detail = new IndentDetail(
                item, department, "Initial purpose", BigDecimal.ZERO, new BigDecimal("2.000"), date.plusDays(2));
        ReflectionTestUtils.setField(detail, "id", 100L);
        indent.addDetail(detail);

        when(indentRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(indent));

        UpdateIndentCommand update = new UpdateIndentCommand(List.of(new DraftDetailUpdate(
                100L, "Updated purpose", new BigDecimal("3.750"), date.plusDays(5), "BOX")));

        Indent updated = indentService.updateDraftIndent(10L, update);

        assertThat(updated.getCreatedBy()).isEqualTo("Original Creator");
        assertThat(updated.getRemark()).isEqualTo("Initial");
        assertThat(detail.getPurpose()).isEqualTo("Updated purpose");
        assertThat(detail.getRequiredQuantity()).isEqualByComparingTo("3.750");
        assertThat(detail.getRequiredDate()).isEqualTo(date.plusDays(5));
        assertThat(detail.getUnit()).isEqualTo("BOX");
        assertThat(item.getUnit()).isEqualTo("NOS");
    }

    @Test
    void submittedIndentCannotBeEditedOrResubmitted() {
        Indent indent = new Indent(
                "IND-20261209-0002",
                indentType,
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                department,
                "User",
                null);
        IndentDetail detail = new IndentDetail(
                item, department, "Use", BigDecimal.ZERO, new BigDecimal("5.000"), LocalDate.of(2026, 12, 15));
        ReflectionTestUtils.setField(detail, "id", 1L);
        indent.addDetail(detail);
        indent.submit();

        when(indentRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(indent));

        UpdateIndentCommand update = new UpdateIndentCommand(List.of(new DraftDetailUpdate(
                1L, "Edited", new BigDecimal("5.000"), LocalDate.of(2026, 12, 15), "NOS")));

        assertThatThrownBy(() -> indentService.updateDraftIndent(5L, update))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> indentService.submitIndent(5L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void removeDetailValidatesOwnershipBeforeLastDetailRule() {
        Indent indent = new Indent(
                "IND-20261209-0003",
                indentType,
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                department,
                "User",
                null);
        IndentDetail detail = new IndentDetail(
                item, department, "Use", BigDecimal.ZERO, new BigDecimal("1.000"), LocalDate.of(2026, 12, 15));
        ReflectionTestUtils.setField(detail, "id", 1L);
        indent.addDetail(detail);

        when(indentRepository.findByIdForUpdate(6L)).thenReturn(Optional.of(indent));

        assertThatThrownBy(() -> indentService.removeDetailFromDraft(6L, 999L))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThatThrownBy(() -> indentService.removeDetailFromDraft(6L, 1L))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void removeDetailSucceedsWhenMultipleDetailsExist() {
        Indent indent = new Indent(
                "IND-20261209-0004",
                indentType,
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                department,
                "User",
                null);
        IndentDetail d1 = new IndentDetail(
                item, department, "Use 1", BigDecimal.ZERO, new BigDecimal("1.000"), LocalDate.of(2026, 12, 15));
        IndentDetail d2 = new IndentDetail(
                item, department, "Use 2", BigDecimal.ZERO, new BigDecimal("2.000"), LocalDate.of(2026, 12, 16));
        ReflectionTestUtils.setField(d1, "id", 1L);
        ReflectionTestUtils.setField(d2, "id", 2L);
        indent.addDetail(d1);
        indent.addDetail(d2);

        when(indentRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(indent));

        Indent updated = indentService.removeDetailFromDraft(7L, 1L);

        assertThat(updated.getDetails()).containsExactly(d2);
    }
}
