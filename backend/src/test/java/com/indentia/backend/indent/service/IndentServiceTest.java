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

import com.indentia.backend.common.exception.BusinessRuleException;
import com.indentia.backend.indent.dto.CreateIndentCommand;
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
    void createDraftIndentRequiresAtLeastOneDetailAndPositiveQuantity() {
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
        indent.addDetail(new IndentDetail(
                item, department, "Use", BigDecimal.ZERO, new BigDecimal("5.000"), LocalDate.of(2026, 12, 15)));
        indent.submit();

        when(indentRepository.findById(5L)).thenReturn(Optional.of(indent));

        UpdateIndentCommand update = new UpdateIndentCommand(
                1L,
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                1L,
                "User",
                "Edited",
                List.of(new IndentDetailInput(1L, 1L, "Use", new BigDecimal("5.000"), LocalDate.of(2026, 12, 15))));

        assertThatThrownBy(() -> indentService.updateDraftIndent(5L, update))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> indentService.submitIndent(5L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void cannotRemoveLastDetailRowFromDraft() {
        Indent indent = new Indent(
                "IND-20261209-0003",
                indentType,
                LocalDate.of(2026, 12, 9),
                LocalTime.NOON,
                department,
                "User",
                null);
        indent.addDetail(new IndentDetail(
                item, department, "Use", BigDecimal.ZERO, new BigDecimal("1.000"), LocalDate.of(2026, 12, 15)));

        when(indentRepository.findById(6L)).thenReturn(Optional.of(indent));

        assertThatThrownBy(() -> indentService.removeDetailFromDraft(6L, 1L))
                .isInstanceOf(BusinessRuleException.class);
    }
}
