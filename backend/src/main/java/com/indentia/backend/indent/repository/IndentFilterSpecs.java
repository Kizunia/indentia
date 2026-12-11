package com.indentia.backend.indent.repository;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import com.indentia.backend.common.persistence.LikePatterns;
import com.indentia.backend.indent.dto.IndentListQuery;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;

/**
 * The list filters as query conditions (domain rules: list). They combine with AND. The scope of the user is added
 * separately ({@code IndentScopeSpecs}).
 */
public final class IndentFilterSpecs {

    private IndentFilterSpecs() {}

    /** Every filter except the search box. */
    public static Specification<Indent> filters(IndentListQuery q) {
        List<Specification<Indent>> all = new ArrayList<>();
        if (q.indentTypeId() != null) {
            all.add((root, query, cb) -> cb.equal(root.get("indentType").get("id"), q.indentTypeId()));
        }
        if (q.status() != null) {
            all.add((root, query, cb) -> cb.equal(root.get("status"), q.status()));
        }
        if (q.departmentId() != null) {
            all.add(headerOrAnyLineDepartment(q.departmentId()));
        }
        if (q.createdBy() != null) {
            all.add((root, query, cb) ->
                    cb.equal(cb.lower(root.get("createdBy")), q.createdBy().toLowerCase()));
        }
        if (q.date() != null) {
            all.add((root, query, cb) -> cb.equal(root.get("indentDate"), q.date()));
        }
        if (q.dateFrom() != null) {
            all.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("indentDate"), q.dateFrom()));
        }
        if (q.dateTo() != null) {
            all.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("indentDate"), q.dateTo()));
        }
        return Specification.allOf(all);
    }

    /** The indent number is one of {@code numbers} (an explicit selection). */
    public static Specification<Indent> numberIn(java.util.Collection<String> numbers) {
        return (root, query, cb) -> root.get("indentNumber").in(numbers);
    }

    /** The indent number equals {@code term} (the match that is listed first). */
    public static Specification<Indent> numberEquals(String term) {
        return (root, query, cb) -> cb.equal(root.get("indentNumber"), term);
    }

    /** The indent number contains {@code term}, case-insensitive, with {@code %}, {@code _} and {@code \} literal. */
    public static Specification<Indent> numberContains(String term) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("indentNumber")), LikePatterns.contains(term), LikePatterns.ESCAPE);
    }

    /** The header department, or the department of any line (DEC-022). */
    private static Specification<Indent> headerOrAnyLineDepartment(Long departmentId) {
        return (root, query, cb) -> {
            Subquery<Long> lines = query.subquery(Long.class);
            Root<IndentDetail> detail = lines.from(IndentDetail.class);
            lines.select(detail.get("id"))
                    .where(
                            cb.equal(detail.get("indent"), root),
                            cb.equal(detail.get("department").get("id"), departmentId));
            return cb.or(cb.equal(root.get("department").get("id"), departmentId), cb.exists(lines));
        };
    }
}
