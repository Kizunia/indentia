package com.indentia.backend.indent.repository;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.indentia.backend.indent.entity.Indent;

/** Queries that Spring Data cannot derive: they take a {@link Specification} but return something other than entities. */
public interface IndentRepositoryCustom {

    /** The distinct {@code created_by} values (emails) of the indents matching {@code spec}, in ascending order. */
    List<String> findDistinctCreators(Specification<Indent> spec);

    /** The ids of the indents matching {@code spec}, newest first ({@code indent_date DESC, id DESC}). Ids only: cheap for any size. */
    List<Long> findIdsNewestFirst(Specification<Indent> spec);
}
