package com.indentia.backend.indent.access;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.SeededIntegrationTest;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.service.DepartmentLookupService;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.Role;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The scope as a SQL condition, against the sample indents (18 in total: 14 submitted, 4 drafts).
 * Counts follow from the sample data: for example Amit created 5, and the Production department has 7
 * indents with Production as the header plus 1 (Neha's) with a Production line.
 */
@Transactional // lazy associations are read in the assertions; the test rolls back
class IndentScopeSpecsIntegrationTest extends SeededIntegrationTest {

    @Autowired
    IndentRepository indents;

    @Autowired
    DepartmentLookupService departments;

    @Autowired
    AccessPolicy policy;

    private CurrentUser user(String email, Role role, String departmentCode) {
        Long departmentId = departmentCode == null
                ? null
                : departments.findIdByCode(departmentCode).orElseThrow();
        return new CurrentUser(1L, email, email, role.name(), departmentId);
    }

    private List<Indent> visibleTo(CurrentUser user, Action action) {
        return indents.findAll(IndentScopeSpecs.forScope(policy.scopeFor(user, action), user));
    }

    @Test
    void allScopeSeesEveryIndent() {
        CurrentUser admin = user("rohit.deshmukh@ex.com", Role.ADMIN, null);
        CurrentUser purchase = user("soham.kale@ex.com", Role.PURCHASE_EMPLOYEE, null);

        assertThat(visibleTo(admin, Action.VIEW)).hasSize(18);
        assertThat(visibleTo(purchase, Action.VIEW)).hasSize(18);
    }

    @Test
    void ownScopeSeesOnlyTheUsersOwnIndents() {
        CurrentUser amit = user("amit.patil@ex.com", Role.DEPARTMENT_EMPLOYEE, "PRODUCTION");

        List<Indent> visible = visibleTo(amit, Action.VIEW);

        assertThat(visible).hasSize(5);
        assertThat(visible)
                .allSatisfy(indent -> assertThat(indent.getCreatedBy()).isEqualTo("amit.patil@ex.com"));
    }

    @Test
    void ownScopeMatchesTheEmailIgnoringCase() {
        CurrentUser shouting = user("AMIT.PATIL@EX.COM", Role.DEPARTMENT_EMPLOYEE, "PRODUCTION");

        assertThat(visibleTo(shouting, Action.VIEW)).hasSize(5);
    }

    @Test
    void departmentScopeMatchesTheHeaderOrAnyLineDepartment() {
        CurrentUser sneha = user("sneha.joshi@ex.com", Role.DEPARTMENT_HEAD, "PRODUCTION");

        List<Indent> visible = visibleTo(sneha, Action.VIEW);

        // Header Production: 7 indents. Plus Neha's Maintenance indent that has a Production line: 8.
        assertThat(visible).hasSize(8);
        assertThat(visible).anySatisfy(indent -> {
            assertThat(indent.getDepartment().getDepartmentCode()).isEqualTo("MAINTENANCE");
            assertThat(indent.getCreatedBy()).isEqualTo("neha.kulkarni@ex.com");
        });
    }

    @Test
    void departmentScopeOfAnotherDepartment() {
        CurrentUser maintenanceHead = user("head.maintenance@ex.com", Role.DEPARTMENT_HEAD, "MAINTENANCE");

        assertThat(visibleTo(maintenanceHead, Action.VIEW)).hasSize(4);
    }

    @Test
    void departmentScopeWithoutADepartmentMatchesNothing() {
        CurrentUser orphanHead = user("orphan@ex.com", Role.DEPARTMENT_HEAD, null);

        assertThat(visibleTo(orphanHead, Action.VIEW)).isEmpty();
    }

    @Test
    void noneScopeAndUnknownRolesMatchNothing() {
        CurrentUser store = user("vikram.rane@ex.com", Role.STORE_EMPLOYEE, null);
        CurrentUser stranger = new CurrentUser(1L, "x@ex.com", "X", "SUPERUSER", 1L);

        // The store employee may view everything but edit nothing: the edit scope is NONE.
        assertThat(visibleTo(store, Action.EDIT)).isEmpty();
        assertThat(visibleTo(stranger, Action.VIEW)).isEmpty();
    }

    @Test
    void scopeCanBeCombinedWithAnotherCondition() {
        CurrentUser sneha = user("sneha.joshi@ex.com", Role.DEPARTMENT_HEAD, "PRODUCTION");

        long drafts = indents.count(IndentScopeSpecs.forScope(Scope.DEPARTMENT, sneha)
                .and((root, query, cb) ->
                        cb.equal(root.get("status"), com.indentia.backend.indent.enums.IndentStatus.DRAFT)));

        // Production drafts: Amit's 2026-10-26 only (Sneha's own drafts are in Quality Control).
        assertThat(drafts).isEqualTo(1);
    }
}
