package com.indentia.backend.indent.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.IndentDetail;

public interface IndentDetailRepository extends JpaRepository<IndentDetail, Long> {

    List<IndentDetail> findAllByIndentIdOrderByIdAsc(Long indentId);
}
