package com.indentia.backend.indent.access;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.security.CurrentUser;

/**
 * Turns a {@link Scope} into a query condition, so list, creator and export queries read only the indents the
 * user may see. The same rules as {@link AccessPolicy#can(CurrentUser, Action, AuthorizableIndent)}, but in SQL.
 */
public final class IndentScopeSpecs {

    private IndentScopeSpecs() {}

    /** Indents inside {@code scope} for this user. {@link Scope#NONE}, or a department scope without a department, match nothing. */
    public static Specification<Indent> forScope(Scope scope, CurrentUser user) {
        return switch (scope) {
            case ALL -> (root, query, cb) -> cb.conjunction();
            case OWN -> ownedBy(user.email());
            case DEPARTMENT -> user.departmentId() == null ? none() : inDepartment(user.departmentId());
            case NONE -> none();
        };
    }

    private static Specification<Indent> none() {
        return (root, query, cb) -> cb.disjunction();
    }

    private static Specification<Indent> ownedBy(String email) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("createdBy")), email.toLowerCase());
    }

    /** The header department, or any line's department, is {@code departmentId}. */
    private static Specification<Indent> inDepartment(Long departmentId) {
        return (root, query, cb) -> {
            Subquery<Long> lines = query.subquery(Long.class);
            Root<IndentDetail> detail = lines.from(IndentDetail.class);
            lines.select(detail.get("id"))
                    .where(
                            cb.equal(detail.get("indent"), root),
                            cb.equal(detail.get("department").get("id"), departmentId));
            Predicate header = cb.equal(root.get("department").get("id"), departmentId);
            return cb.or(header, cb.exists(lines));
        };
    }
}
