package com.indentia.backend.indent.access;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.indentia.backend.user.Role;

import static com.indentia.backend.indent.access.Action.CREATE;
import static com.indentia.backend.indent.access.Action.DELETE;
import static com.indentia.backend.indent.access.Action.EDIT;
import static com.indentia.backend.indent.access.Action.EXPORT;
import static com.indentia.backend.indent.access.Action.PRINT;
import static com.indentia.backend.indent.access.Action.SUBMIT;
import static com.indentia.backend.indent.access.Action.VIEW;
import static com.indentia.backend.indent.access.Scope.ALL;
import static com.indentia.backend.indent.access.Scope.DEPARTMENT;
import static com.indentia.backend.indent.access.Scope.NONE;
import static com.indentia.backend.indent.access.Scope.OWN;

/**
 * Which role may do what, and how far (docs/plan/contracts/permissions.md, ADR 0008).
 *
 * <p>PROVISIONAL (prototype DEC-004): the SRS leaves the matrix open, so this table is the one place to change
 * once the company confirms it. Keep {@code docs/product/rules/roles-and-permissions.md} in step.
 *
 * <p>A role missing from the table, including the legacy {@code USER}, {@code APPROVER} and
 * {@code STORE_KEEPER}, gets {@link Scope#NONE} for every action: deny by default.
 * Edit, submit and delete also require a Draft; that status rule lives with the domain services, not here.
 */
@Component
public class PermissionMatrix {

    private final Map<Role, Map<Action, Scope>> table = new EnumMap<>(Role.class);

    public PermissionMatrix() {
        table.put(
                Role.DEPARTMENT_EMPLOYEE,
                Map.of(VIEW, OWN, CREATE, ALL, EDIT, OWN, SUBMIT, OWN, DELETE, OWN, EXPORT, OWN, PRINT, OWN));
        table.put(
                Role.DEPARTMENT_HEAD,
                Map.of(
                        VIEW,
                        DEPARTMENT,
                        CREATE,
                        ALL,
                        EDIT,
                        DEPARTMENT,
                        SUBMIT,
                        DEPARTMENT,
                        DELETE,
                        DEPARTMENT,
                        EXPORT,
                        DEPARTMENT,
                        PRINT,
                        DEPARTMENT));
        table.put(
                Role.PURCHASE_EMPLOYEE,
                Map.of(VIEW, ALL, CREATE, NONE, EDIT, NONE, SUBMIT, NONE, DELETE, NONE, EXPORT, ALL, PRINT, ALL));
        table.put(
                Role.STORE_EMPLOYEE,
                Map.of(VIEW, ALL, CREATE, NONE, EDIT, NONE, SUBMIT, NONE, DELETE, NONE, EXPORT, ALL, PRINT, ALL));
        table.put(
                Role.ADMIN,
                Map.of(VIEW, ALL, CREATE, ALL, EDIT, ALL, SUBMIT, ALL, DELETE, ALL, EXPORT, ALL, PRINT, ALL));
    }

    /** The scope a role gives for an action; {@link Scope#NONE} when the role has no entry. */
    public Scope scope(Role role, Action action) {
        return table.getOrDefault(role, Map.of()).getOrDefault(action, Scope.NONE);
    }
}
