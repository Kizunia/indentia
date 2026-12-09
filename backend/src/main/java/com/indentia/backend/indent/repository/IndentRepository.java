package com.indentia.backend.indent.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.enums.IndentStatus;

public interface IndentRepository
        extends JpaRepository<Indent, Long>, JpaSpecificationExecutor<Indent>, IndentRepositoryCustom {

    Optional<Indent> findByIndentNumber(String indentNumber);

    /** Used by the sample-data seeder to recognise an indent it already created. */
    boolean existsByIndentDateAndIndentTimeAndCreatedBy(LocalDate indentDate, LocalTime indentTime, String createdBy);

    List<Indent> findAllByStatusOrderByIndentDateDescIdDesc(IndentStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Indent i WHERE i.id = :id")
    Optional<Indent> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"indentType", "department", "details", "details.item", "details.department"})
    Optional<Indent> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"indentType", "department", "details", "details.item", "details.department"})
    List<Indent> findAllWithDetailsByStatusOrderByIndentDateDescIdDesc(IndentStatus status);

    /** A page of the list: the two masters every summary shows are loaded with it. */
    @Override
    @EntityGraph(attributePaths = {"indentType", "department"})
    Page<Indent> findAll(Specification<Indent> spec, Pageable pageable);

    /** Full indents for the export: masters, lines and the lines' departments; the caller restores the order. */
    @EntityGraph(attributePaths = {"indentType", "department", "details", "details.department", "details.item"})
    List<Indent> findAllByIdIn(java.util.Collection<Long> ids);

    /** One indent by its number, with its masters, lines and the lines' masters (one query). */
    @EntityGraph(attributePaths = {"indentType", "department", "details", "details.item", "details.department"})
    Optional<Indent> findOne(Specification<Indent> spec);
}
