package com.indentia.backend.indent.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.indent.repository.ItemRepository;

/**
 * Resolves the ids and values of a request against the masters. Each lookup requires the master to exist and to be
 * active; otherwise it fails with {@code VALIDATION_FAILED} on the given field path and the prototype's message.
 */
@Component
@Transactional(readOnly = true)
public class MasterLookup {

    private final IndentTypeRepository indentTypes;
    private final DepartmentRepository departments;
    private final ItemRepository items;

    public MasterLookup(IndentTypeRepository indentTypes, DepartmentRepository departments, ItemRepository items) {
        this.indentTypes = indentTypes;
        this.departments = departments;
        this.items = items;
    }

    public IndentType indentType(Long id, String path) {
        return indentTypes
                .findById(id)
                .filter(IndentType::isActive)
                .orElseThrow(() -> AppException.validation(path, "Select a valid indent type."));
    }

    public Department department(Long id, String path) {
        return departments
                .findById(id)
                .filter(Department::isActive)
                .orElseThrow(() -> AppException.validation(path, "Select a valid department."));
    }

    public Item item(Long id, String path) {
        return items.findByIdAndActiveTrue(id).orElseThrow(() -> AppException.validation(path, "Select a valid item."));
    }

    /** The units a line may use: the distinct units of the active items, sorted case-insensitively. */
    public List<String> units() {
        return items.findDistinctActiveUnits().stream()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    /** The canonical spelling of {@code unit} if it is one of the active units (case-insensitive), else a field error. */
    public String unit(String unit, String path) {
        Optional<String> match = units().stream()
                .filter(candidate -> candidate.equalsIgnoreCase(unit.trim()))
                .findFirst();
        return match.orElseThrow(() -> AppException.validation(path, "Select a valid unit."));
    }
}
