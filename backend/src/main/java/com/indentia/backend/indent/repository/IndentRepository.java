package com.indentia.backend.indent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.enums.IndentStatus;

public interface IndentRepository extends JpaRepository<Indent, Long> {

    Optional<Indent> findByIndentNumber(String indentNumber);

    List<Indent> findAllByStatusOrderByIndentDateDescIdDesc(IndentStatus status);
}
