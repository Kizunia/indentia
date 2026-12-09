package com.indentia.backend.indent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.IndentType;

public interface IndentTypeRepository extends JpaRepository<IndentType, Long> {

    List<IndentType> findAllByActiveTrueOrderByNameAsc();

    Optional<IndentType> findByNameIgnoreCase(String name);
}
