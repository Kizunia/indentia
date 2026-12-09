package com.indentia.backend.indent.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.repository.DepartmentRepository;
import com.indentia.backend.user.DepartmentDirectory;

/** Answers the {@code user} feature's questions about departments, which this feature owns. */
@Service
@Transactional(readOnly = true)
public class DepartmentLookupService implements DepartmentDirectory {

    private final DepartmentRepository departmentRepository;

    public DepartmentLookupService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public Optional<Long> findIdByCode(String departmentCode) {
        return departmentRepository.findByDepartmentCode(departmentCode).map(Department::getId);
    }
}
