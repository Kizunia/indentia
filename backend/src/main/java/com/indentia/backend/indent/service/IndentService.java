package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class IndentService {

    private static final int MAX_QUANTITY_SCALE = 3;

    private final IndentRepository indentRepository;
    private final IndentTypeRepository indentTypeRepository;
    private final DepartmentRepository departmentRepository;
    private final ItemRepository itemRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final StockService stockService;

    public IndentService(
            IndentRepository indentRepository,
            IndentTypeRepository indentTypeRepository,
            DepartmentRepository departmentRepository,
            ItemRepository itemRepository,
            CodeGeneratorService codeGeneratorService,
            StockService stockService) {
        this.indentRepository = indentRepository;
        this.indentTypeRepository = indentTypeRepository;
        this.departmentRepository = departmentRepository;
        this.itemRepository = itemRepository;
        this.codeGeneratorService = codeGeneratorService;
        this.stockService = stockService;
    }

    @Transactional
    public Indent createDraftIndent(CreateIndentCommand command) {
        validateIndentHeader(command.indentTypeId(), command.indentDate(), command.departmentId(), command.createdBy());
        validateDetailListNotEmpty(command.details());

        IndentType indentType = getActiveIndentType(command.indentTypeId());
        Department department = getActiveDepartment(command.departmentId());
        LocalTime indentTime = command.indentTime() != null ? command.indentTime() : LocalTime.now();
        String indentNumber = codeGeneratorService.generateIndentNumber(command.indentDate());

        Indent indent = new Indent(
                indentNumber,
                indentType,
                command.indentDate(),
                indentTime,
                department,
                command.createdBy().trim(),
                command.remark());

        for (IndentDetailInput detailInput : command.details()) {
            indent.addDetail(buildDetail(detailInput));
        }
        return indentRepository.save(indent);
    }

    @Transactional
    public Indent updateDraftIndent(Long indentId, UpdateIndentCommand command) {
        if (command == null || command.details() == null || command.details().isEmpty()) {
            throw new BusinessRuleException("An indent must contain at least one detail row");
        }

        Indent indent = getIndentForUpdate(indentId);
        ensureDraft(indent, "Submitted indents cannot be edited");

        for (DraftDetailUpdate update : command.details()) {
            if (update == null || update.detailId() == null) {
                throw new BusinessRuleException("Detail ID is required when updating draft details");
            }
            IndentDetail detail = indent.getDetails().stream()
                    .filter(d -> update.detailId().equals(d.getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("IndentDetail", update.detailId()));

            validateRequiredQuantity(update.requiredQuantity());
            if (update.requiredDate() == null) {
                throw new BusinessRuleException("Required date is required for indent detail");
            }
            if (update.unit() == null || update.unit().isBlank()) {
                throw new BusinessRuleException("Unit is required for indent detail");
            }

            detail.setPurpose(update.purpose());
            detail.setRequiredQuantity(update.requiredQuantity());
            detail.setRequiredDate(update.requiredDate());
            detail.setUnit(update.unit().trim());
        }

        return indentRepository.save(indent);
    }

    @Transactional
    public Indent addDetailToDraft(Long indentId, IndentDetailInput detailInput) {
        Indent indent = getIndentForUpdate(indentId);
        ensureDraft(indent, "Submitted indents cannot be edited");
        indent.addDetail(buildDetail(detailInput));
        return indentRepository.save(indent);
    }

    @Transactional
    public Indent removeDetailFromDraft(Long indentId, Long detailId) {
        Indent indent = getIndentForUpdate(indentId);
        ensureDraft(indent, "Submitted indents cannot be edited");

        IndentDetail target = indent.getDetails().stream()
                .filter(d -> detailId.equals(d.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("IndentDetail", detailId));

        if (indent.getDetails().size() <= 1) {
            throw new BusinessRuleException("The last detail row of an indent cannot be deleted");
        }

        indent.removeDetail(target);
        return indentRepository.save(indent);
    }

    @Transactional
    public Indent submitIndent(Long indentId) {
        Indent indent = getIndentForUpdate(indentId);
        ensureDraft(indent, "Submitted indents cannot be submitted again");

        if (indent.getDetails().isEmpty()) {
            throw new BusinessRuleException("An indent must contain at least one detail row");
        }

        indent.submit();
        return indentRepository.save(indent);
    }

    @Transactional
    public void deleteIndent(Long indentId) {
        Indent indent = getIndentForUpdate(indentId);
        indentRepository.delete(indent);
    }

    @Transactional(readOnly = true)
    public Indent getIndent(Long indentId) {
        return indentRepository
                .findWithDetailsById(indentId)
                .orElseThrow(() -> new ResourceNotFoundException("Indent", indentId));
    }

    @Transactional(readOnly = true)
    public List<Indent> getIndentsByStatus(IndentStatus status) {
        return indentRepository.findAllWithDetailsByStatusOrderByIndentDateDescIdDesc(status);
    }

    private Indent getIndentForUpdate(Long indentId) {
        return indentRepository
                .findByIdForUpdate(indentId)
                .orElseThrow(() -> new ResourceNotFoundException("Indent", indentId));
    }

    private IndentDetail buildDetail(IndentDetailInput input) {
        if (input == null) {
            throw new BusinessRuleException("Indent detail cannot be null");
        }
        if (input.itemId() == null) {
            throw new BusinessRuleException("Item is required for indent detail");
        }
        if (input.departmentId() == null) {
            throw new BusinessRuleException("Department is required for indent detail");
        }
        if (input.requiredDate() == null) {
            throw new BusinessRuleException("Required date is required for indent detail");
        }
        validateRequiredQuantity(input.requiredQuantity());

        Item item = itemRepository
                .findById(input.itemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item", input.itemId()));
        if (!item.isActive()) {
            throw new BusinessRuleException("Cannot add inactive item to indent: " + item.getItemCode());
        }

        Department detailDepartment = getActiveDepartment(input.departmentId());
        BigDecimal currentStock = stockService.getCurrentQuantity(item.getItemCode());

        IndentDetail detail = new IndentDetail(
                item, detailDepartment, input.purpose(), currentStock, input.requiredQuantity(), input.requiredDate());
        if (input.unit() != null && !input.unit().isBlank()) {
            detail.setUnit(input.unit().trim());
        }
        return detail;
    }

    private IndentType getActiveIndentType(Long indentTypeId) {
        IndentType indentType = indentTypeRepository
                .findById(indentTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("IndentType", indentTypeId));
        if (!indentType.isActive()) {
            throw new BusinessRuleException("Indent type is inactive: " + indentType.getName());
        }
        return indentType;
    }

    private Department getActiveDepartment(Long departmentId) {
        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));
        if (!department.isActive()) {
            throw new BusinessRuleException("Department is inactive: " + department.getDepartmentCode());
        }
        return department;
    }

    private static void ensureDraft(Indent indent, String message) {
        if (indent.getStatus() != IndentStatus.DRAFT) {
            throw new BusinessRuleException(message);
        }
    }

    private static void validateRequiredQuantity(BigDecimal requiredQuantity) {
        if (requiredQuantity == null || requiredQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Required quantity must be greater than zero");
        }
        if (requiredQuantity.stripTrailingZeros().scale() > MAX_QUANTITY_SCALE) {
            throw new BusinessRuleException("Required quantity must have at most 3 decimal places");
        }
    }

    private static void validateIndentHeader(
            Long indentTypeId, LocalDate indentDate, Long departmentId, String createdBy) {
        if (indentTypeId == null) {
            throw new BusinessRuleException("Indent type is required");
        }
        if (indentDate == null) {
            throw new BusinessRuleException("Indent date is required");
        }
        if (departmentId == null) {
            throw new BusinessRuleException("Indent department is required");
        }
        if (createdBy == null || createdBy.isBlank()) {
            throw new BusinessRuleException("Created by is required");
        }
    }

    private static void validateDetailListNotEmpty(List<IndentDetailInput> details) {
        if (details == null || details.isEmpty()) {
            throw new BusinessRuleException("An indent must contain at least one detail row");
        }
    }
}
