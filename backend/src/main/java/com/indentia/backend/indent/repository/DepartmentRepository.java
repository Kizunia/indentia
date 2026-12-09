package com.indentia.backend.indent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findAllByActiveTrueOrderByDepartmentNameAsc();

    Optional<Department> findByDepartmentCode(String departmentCode);
}
