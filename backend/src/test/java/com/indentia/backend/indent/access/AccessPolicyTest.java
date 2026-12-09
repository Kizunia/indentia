package com.indentia.backend.indent.access;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.Role;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The access policy, with no Spring and no database. Port of the prototype's {@code authorize.test.ts}: the
 * expected matrix is written out here, independently of {@link PermissionMatrix}, so a typo in either shows up.
 * Covers every role x action x (own / same department / other department / line in department) and every
 * status for the permission flags.
 */
class AccessPolicyTest {

    private static final Scope N = Scope.NONE;
    private static final Scope O = Scope.OWN;
    private static final Scope D = Scope.DEPARTMENT;
    private static final Scope A = Scope.ALL;

    /** docs/plan/contracts/permissions.md, one row per role, columns in {@link Action} order. */
    private static final Map<Role, List<Scope>> EXPECTED = Map.of(
            //                                     view create edit submit delete export print
            Role.DEPARTMENT_EMPLOYEE, List.of(O, A, O, O, O, O, O),
            Role.DEPARTMENT_HEAD, List.of(D, A, D, D, D, D, D),
            Role.PURCHASE_EMPLOYEE, List.of(A, N, N, N, N, A, A),
            Role.STORE_EMPLOYEE, List.of(A, N, N, N, N, A, A),
            Role.ADMIN, List.of(A, A, A, A, A, A, A));

    private static final PermissionMatrix MATRIX = new PermissionMatrix();
    private static final AccessPolicy POLICY = new AccessPolicy(MATRIX);

    // The user is "u1" in department 1; indents are described relative to them.
    private static final CurrentUser U1 = user(Role.DEPARTMENT_EMPLOYEE.name(), 1L);
    private static final Map<String, AuthorizableIndent> INDENTS = Map.of(
            "own", new AuthorizableIndent("u1@ex.com", Set.of(9L)),
            "sameDept", new AuthorizableIndent("u2@ex.com", Set.of(1L)),
            "otherDept", new AuthorizableIndent("u2@ex.com", Set.of(2L)),
            "lineInDept", new AuthorizableIndent("u2@ex.com", Set.of(2L, 1L)));

    private static CurrentUser user(String role, Long departmentId) {
        return new CurrentUser(1L, "u1@ex.com", "Test User", role, departmentId);
    }

    private static CurrentUser as(Role role) {
        return user(role.name(), 1L);
    }

    private static Scope expected(Role role, Action action) {
        List<Scope> row = EXPECTED.get(role);
        return row == null ? Scope.NONE : row.get(action.ordinal());
    }

    /** What the scope should say about an indent, worked out from the scope alone. */
    private static boolean expectedAllowed(Scope scope, String relation) {
        return switch (scope) {
            case ALL -> true;
            case NONE -> false;
            case OWN -> relation.equals("own");
            case DEPARTMENT -> relation.equals("sameDept") || relation.equals("lineInDept");
        };
    }

    static Stream<Arguments> everyRoleActionAndRelation() {
        List<Arguments> cases = new ArrayList<>();
        for (Role role : Role.values()) {
            for (Action action : Action.values()) {
                for (String relation : INDENTS.keySet().stream().sorted().toList()) {
                    cases.add(Arguments.of(role, action, relation));
                }
            }
        }
        return cases.stream();
    }

    // ---- the matrix ----

    @Test
    void theMatrixMatchesTheDocumentedTable() {
        for (Role role : EXPECTED.keySet()) {
            for (Action action : Action.values()) {
                assertThat(MATRIX.scope(role, action)).as("%s %s", role, action).isEqualTo(expected(role, action));
            }
        }
    }

    @Test
    void legacyRolesHaveNoMatrixEntries() {
        for (Role legacy : List.of(Role.USER, Role.APPROVER, Role.STORE_KEEPER)) {
            for (Action action : Action.values()) {
                assertThat(MATRIX.scope(legacy, action))
                        .as("%s %s", legacy, action)
                        .isEqualTo(Scope.NONE);
            }
        }
    }

    // ---- can() ----

    @ParameterizedTest(name = "{0} {1} on {2} indent")
    @MethodSource("everyRoleActionAndRelation")
    void canChecksTheScopeAgainstTheIndent(Role role, Action action, String relation) {
        boolean allowed = expectedAllowed(expected(role, action), relation);

        assertThat(POLICY.can(as(role), action, INDENTS.get(relation))).isEqualTo(allowed);
    }

    @Test
    void listLevelCheckIsTrueWheneverTheScopeIsNotNone() {
        for (Role role : Role.values()) {
            for (Action action : Action.values()) {
                assertThat(POLICY.can(as(role), action))
                        .as("%s %s", role, action)
                        .isEqualTo(expected(role, action) != Scope.NONE);
            }
        }
    }

    // ---- deny by default ----

    @Test
    void nobodySignedInGrantsNothing() {
        for (Action action : Action.values()) {
            assertThat(POLICY.can(null, action)).isFalse();
            assertThat(POLICY.scopeFor(null, action)).isEqualTo(Scope.NONE);
        }
        assertThat(POLICY.allowedActions(null)).isEmpty();
    }

    @Test
    void unknownEmptyOrWronglyCasedRolesGrantNothing() {
        for (String role : List.of("", "SUPERUSER", "admin", "Admin", "ADMIN ", "__proto__")) {
            CurrentUser user = user(role, 1L);
            for (Action action : Action.values()) {
                assertThat(POLICY.can(user, action)).as("%s %s", role, action).isFalse();
                assertThat(POLICY.can(user, action, INDENTS.get("own"))).isFalse();
            }
            assertThat(POLICY.allowedActions(user)).isEmpty();
        }
    }

    @Test
    void legacyRolesGrantNothing() {
        for (Role legacy : List.of(Role.USER, Role.APPROVER, Role.STORE_KEEPER)) {
            assertThat(POLICY.allowedActions(as(legacy))).as(legacy.name()).isEmpty();
        }
    }

    @Test
    void departmentScopeWithoutADepartmentMatchesNothing() {
        CurrentUser head = user(Role.DEPARTMENT_HEAD.name(), null);

        for (String relation : INDENTS.keySet()) {
            assertThat(POLICY.can(head, Action.VIEW, INDENTS.get(relation)))
                    .as(relation)
                    .isFalse();
        }
        // The action itself is still on offer at list level: the query then matches no rows.
        assertThat(POLICY.can(head, Action.VIEW)).isTrue();
    }

    @Test
    void ownershipIgnoresEmailCase() {
        AuthorizableIndent mine = new AuthorizableIndent("U1@EX.COM", Set.of(9L));

        assertThat(POLICY.can(as(Role.DEPARTMENT_EMPLOYEE), Action.EDIT, mine)).isTrue();
    }

    // ---- authorize() ----

    @Test
    void authorizeWithoutAUserIsUnauthenticated() {
        assertThatThrownBy(() -> POLICY.authorize(null, Action.VIEW))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.UNAUTHENTICATED));
        assertThatThrownBy(() -> POLICY.authorize(null, Action.VIEW, INDENTS.get("own")))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.UNAUTHENTICATED));
    }

    @Test
    void anActionTheRoleLacksIsForbidden() {
        assertThatThrownBy(() -> POLICY.authorize(as(Role.STORE_EMPLOYEE), Action.CREATE))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.FORBIDDEN));
    }

    @Test
    void anIndentOutsideTheViewScopeIsNotFoundNeverForbidden() {
        // An employee cannot see another employee's indent, so its existence is not revealed.
        assertThatThrownBy(() -> POLICY.authorize(as(Role.DEPARTMENT_EMPLOYEE), Action.EDIT, INDENTS.get("sameDept")))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.NOT_FOUND));
        assertThatThrownBy(() -> POLICY.authorize(as(Role.DEPARTMENT_HEAD), Action.VIEW, INDENTS.get("otherDept")))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test
    void anIndentTheUserMaySeeButNotChangeIsForbidden() {
        assertThatThrownBy(() -> POLICY.authorize(as(Role.PURCHASE_EMPLOYEE), Action.EDIT, INDENTS.get("otherDept")))
                .isInstanceOfSatisfying(
                        AppException.class, ex -> assertThat(ex.code()).isEqualTo(ErrorCode.FORBIDDEN));
    }

    @Test
    void anAllowedActionReturnsQuietly() {
        POLICY.authorize(as(Role.ADMIN), Action.DELETE, INDENTS.get("otherDept"));
        POLICY.authorize(as(Role.DEPARTMENT_EMPLOYEE), Action.EDIT, INDENTS.get("own"));
        POLICY.authorize(as(Role.DEPARTMENT_HEAD), Action.SUBMIT, INDENTS.get("lineInDept"));
        POLICY.authorize(as(Role.DEPARTMENT_EMPLOYEE), Action.CREATE);
    }

    // ---- allowedActions() ----

    @Test
    void allowedActionsListsWhatEachRoleCanDoOnSomeIndents() {
        assertThat(POLICY.allowedActions(as(Role.STORE_EMPLOYEE)))
                .containsExactly(Action.VIEW, Action.EXPORT, Action.PRINT);
        assertThat(POLICY.allowedActions(as(Role.PURCHASE_EMPLOYEE)))
                .containsExactly(Action.VIEW, Action.EXPORT, Action.PRINT);
        assertThat(POLICY.allowedActions(as(Role.ADMIN))).containsExactly(Action.values());
        assertThat(POLICY.allowedActions(as(Role.DEPARTMENT_EMPLOYEE))).containsExactly(Action.values());
    }

    @Test
    void actionCodesAreTheStableExternalNames() {
        assertThat(Stream.of(Action.values()).map(Action::code))
                .containsExactly(
                        "indent.view",
                        "indent.create",
                        "indent.edit",
                        "indent.submit",
                        "indent.delete",
                        "indent.export",
                        "indent.print");
    }

    // ---- permission flags ----

    static Stream<Arguments> everyRoleRelationAndStatus() {
        List<Arguments> cases = new ArrayList<>();
        for (Role role : Role.values()) {
            for (String relation : INDENTS.keySet().stream().sorted().toList()) {
                for (IndentStatus status : IndentStatus.values()) {
                    cases.add(Arguments.of(role, relation, status));
                }
            }
        }
        return cases.stream();
    }

    @ParameterizedTest(name = "{0} on {1} indent, {2}")
    @MethodSource("everyRoleRelationAndStatus")
    void permissionFlagsFollowTheMatrixAndTheDraftRule(Role role, String relation, IndentStatus status) {
        boolean draft = status == IndentStatus.DRAFT;
        IndentPermissions flags = POLICY.permissionsFor(as(role), INDENTS.get(relation), status);

        assertThat(flags.canEdit())
                .as("edit")
                .isEqualTo(draft && expectedAllowed(expected(role, Action.EDIT), relation));
        assertThat(flags.canSubmit())
                .as("submit")
                .isEqualTo(draft && expectedAllowed(expected(role, Action.SUBMIT), relation));
        assertThat(flags.canDelete())
                .as("delete")
                .isEqualTo(draft && expectedAllowed(expected(role, Action.DELETE), relation));
        // Print needs only the permission, never a Draft.
        assertThat(flags.canPrint()).as("print").isEqualTo(expectedAllowed(expected(role, Action.PRINT), relation));
    }

    // ---- scope ----

    @Test
    void widestScopeWins() {
        assertThat(Scope.OWN.widest(Scope.ALL)).isEqualTo(Scope.ALL);
        assertThat(Scope.ALL.widest(Scope.OWN)).isEqualTo(Scope.ALL);
        assertThat(Scope.NONE.widest(Scope.NONE)).isEqualTo(Scope.NONE);
        assertThat(Scope.DEPARTMENT.widest(Scope.OWN)).isEqualTo(Scope.DEPARTMENT);
    }
}
