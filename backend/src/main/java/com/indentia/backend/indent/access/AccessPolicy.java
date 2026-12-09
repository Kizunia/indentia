package com.indentia.backend.indent.access;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.Role;

/**
 * Decides what a user may do with indents (docs/plan/contracts/permissions.md, ADR 0008).
 *
 * <p>Pure logic: no Spring Security, no database. Deny by default: no user, an unknown role, or a department
 * scope without a department grants nothing. The policy only answers questions; services call
 * {@link #authorize} and queries add {@code IndentScopeSpecs} so out-of-scope rows are never read.
 */
@Component
public class AccessPolicy {

    private final PermissionMatrix matrix;

    public AccessPolicy(PermissionMatrix matrix) {
        this.matrix = matrix;
    }

    /** How far {@code action} reaches for this user. A user holds one role today; the widest scope would win. */
    public Scope scopeFor(CurrentUser user, Action action) {
        if (user == null) {
            return Scope.NONE;
        }
        return Role.fromName(user.role())
                .map(role -> Scope.NONE.widest(matrix.scope(role, action)))
                .orElse(Scope.NONE);
    }

    /** Is the action allowed on at least some indents? Use it for menus, buttons and list-level checks. */
    public boolean can(CurrentUser user, Action action) {
        return scopeFor(user, action) != Scope.NONE;
    }

    /** Is the action allowed on this particular indent, given the user's scope? */
    public boolean can(CurrentUser user, Action action, AuthorizableIndent indent) {
        Scope scope = scopeFor(user, action);
        return switch (scope) {
            case NONE -> false;
            case ALL -> true;
            case OWN -> indent.createdBy().equalsIgnoreCase(user.email());
            case DEPARTMENT ->
                user.departmentId() != null && indent.departmentIds().contains(user.departmentId());
        };
    }

    /** Fails with {@code UNAUTHENTICATED} without a user, {@code FORBIDDEN} unless {@link #can(CurrentUser, Action)}. */
    public void authorize(CurrentUser user, Action action) {
        requireUser(user);
        if (!can(user, action)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    /**
     * Authorizes an action on an existing indent. An indent outside the user's view scope is reported as
     * {@code NOT_FOUND}, so its existence is never revealed; one the user may see but not act on is
     * {@code FORBIDDEN}.
     */
    public void authorize(CurrentUser user, Action action, AuthorizableIndent indent) {
        requireUser(user);
        if (!can(user, Action.VIEW, indent)) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }
        if (!can(user, action, indent)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    /** The actions the user may take on at least some indents, in declaration order ({@code GET /api/me}). */
    public List<Action> allowedActions(CurrentUser user) {
        return Arrays.stream(Action.values())
                .filter(action -> can(user, action))
                .toList();
    }

    /** The flags for one indent: edit, submit and delete need a Draft, print only the permission. */
    public IndentPermissions permissionsFor(CurrentUser user, AuthorizableIndent indent, IndentStatus status) {
        boolean draft = status == IndentStatus.DRAFT;
        return new IndentPermissions(
                draft && can(user, Action.EDIT, indent),
                draft && can(user, Action.SUBMIT, indent),
                draft && can(user, Action.DELETE, indent),
                can(user, Action.PRINT, indent));
    }

    private static void requireUser(CurrentUser user) {
        if (user == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
}
