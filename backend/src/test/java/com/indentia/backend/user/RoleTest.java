package com.indentia.backend.user;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleTest {

    @Test
    void thePrototypeRolesComeFirstAndTheLegacyOnesAreKept() {
        assertThat(Role.values())
                .containsExactly(
                        Role.DEPARTMENT_EMPLOYEE,
                        Role.DEPARTMENT_HEAD,
                        Role.PURCHASE_EMPLOYEE,
                        Role.STORE_EMPLOYEE,
                        Role.ADMIN,
                        Role.USER,
                        Role.APPROVER,
                        Role.STORE_KEEPER);
    }

    @Test
    void fromNameIsExactAndNeverThrows() {
        assertThat(Role.fromName("ADMIN")).contains(Role.ADMIN);
        assertThat(Role.fromName("DEPARTMENT_HEAD")).contains(Role.DEPARTMENT_HEAD);
        for (String bad : List.of("admin", "Admin", " ADMIN", "", "NOPE")) {
            assertThat(Role.fromName(bad)).as(bad).isEmpty();
        }
        assertThat(Role.fromName(null)).isEmpty();
    }

    @Test
    void authorityHasTheRolePrefix() {
        assertThat(Role.PURCHASE_EMPLOYEE.authority()).isEqualTo("ROLE_PURCHASE_EMPLOYEE");
    }
}
