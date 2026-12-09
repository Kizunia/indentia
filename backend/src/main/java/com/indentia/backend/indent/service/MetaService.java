package com.indentia.backend.indent.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.time.BusinessClock;
import com.indentia.backend.config.IndentProperties;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.dto.MetaResponse;
import com.indentia.backend.indent.dto.RefResponse;
import com.indentia.backend.indent.dto.StatusResponse;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.indent.repository.IndentTypeRepository;
import com.indentia.backend.security.CurrentUser;

/** The active masters and settings the screens need (departments, indent types, units, statuses, today). */
@Service
@Transactional(readOnly = true)
public class MetaService {

    private final DepartmentRepository departments;
    private final IndentTypeRepository indentTypes;
    private final MasterLookup masters;
    private final AccessPolicy policy;
    private final BusinessClock businessClock;
    private final IndentProperties properties;

    public MetaService(
            DepartmentRepository departments,
            IndentTypeRepository indentTypes,
            MasterLookup masters,
            AccessPolicy policy,
            BusinessClock businessClock,
            IndentProperties properties) {
        this.departments = departments;
        this.indentTypes = indentTypes;
        this.masters = masters;
        this.policy = policy;
        this.businessClock = businessClock;
        this.properties = properties;
    }

    public MetaResponse meta(CurrentUser user) {
        policy.authorize(user, Action.VIEW);
        List<RefResponse> departmentRefs = departments.findAllByActiveTrueOrderByDepartmentNameAsc().stream()
                .map(IndentMapper::ref)
                .toList();
        List<RefResponse> typeRefs = indentTypes.findAllByActiveTrueOrderByNameAsc().stream()
                .map(IndentMapper::ref)
                .toList();
        List<StatusResponse> statuses = Arrays.stream(IndentStatus.values())
                .map(s -> new StatusResponse(s.name(), s.label(), s.isEditable()))
                .toList();
        return new MetaResponse(
                departmentRefs,
                typeRefs,
                masters.units(),
                statuses,
                new MetaResponse.Settings(
                        properties.timezone(), properties.allowDuplicateItems(), businessClock.today()));
    }
}
