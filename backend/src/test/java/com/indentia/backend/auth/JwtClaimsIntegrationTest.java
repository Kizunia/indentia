package com.indentia.backend.auth;

import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import com.indentia.backend.SeededIntegrationTest;
import com.indentia.backend.indent.service.DepartmentLookupService;
import com.indentia.backend.user.seed.DemoUser;
import com.indentia.backend.user.seed.DemoUsers;

import static org.assertj.core.api.Assertions.assertThat;

/** Phase 1 exit gate: login works for all six sample users, and the token carries the agreed claims. */
class JwtClaimsIntegrationTest extends SeededIntegrationTest {

    @Autowired
    JwtDecoder jwtDecoder;

    @Autowired
    DepartmentLookupService departments;

    static Stream<DemoUser> demoUsers() {
        return DemoUsers.ALL.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("demoUsers")
    void tokenCarriesSubRoleUidNameAndDepartment(DemoUser demo) throws Exception {
        Jwt jwt = jwtDecoder.decode(login(demo.email(), demo.password()));

        Map<String, Object> claims = jwt.getClaims();
        assertThat(jwt.getSubject()).isEqualTo(demo.email());
        assertThat(claims.get("role")).isEqualTo(demo.role().name());
        assertThat(claims.get("name")).isEqualTo(demo.fullName());
        assertThat(claims.get("uid")).isNotNull();
        if (demo.departmentCode() == null) {
            assertThat(claims)
                    .as("dept is omitted when the user has no department")
                    .doesNotContainKey("dept");
        } else {
            Long expected = departments.findIdByCode(demo.departmentCode()).orElseThrow();
            assertThat(((Number) claims.get("dept")).longValue()).isEqualTo(expected);
        }
    }

    @Test
    void thereAreSixDemoUsersWithTheFiveRoles() {
        assertThat(DemoUsers.ALL).hasSize(6);
        assertThat(DemoUsers.ALL.stream().map(DemoUser::role).distinct()).hasSize(5);
        assertThat(DemoUsers.findById(DemoUsers.DEFAULT_ID)).isPresent();
    }
}
