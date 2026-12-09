package com.indentia.backend.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.indentia.backend.SeededIntegrationTest;
import com.indentia.backend.user.Role;
import com.indentia.backend.user.User;
import com.indentia.backend.user.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthFlowIntegrationTest extends SeededIntegrationTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void loginWithValidCredentialsReturnsToken() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("rohit.deshmukh@ex.com", "Admin@1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void loginWithWrongPasswordReturns401Problem() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("rohit.deshmukh@ex.com", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void loginWithInvalidBodyReturns400() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void meRequiresToken() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void meReturnsCurrentUserWithDepartment() throws Exception {
        String token = login("amit.patil@ex.com", "Emp1@1234");
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("amit.patil@ex.com"))
                .andExpect(jsonPath("$.fullName").value("Amit Patil"))
                .andExpect(jsonPath("$.role").value("DEPARTMENT_EMPLOYEE"))
                .andExpect(jsonPath("$.departmentId").isNumber())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void meOmitsDepartmentForUsersWithout() throws Exception {
        String token = login("rohit.deshmukh@ex.com", "Admin@1234");
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.departmentId").doesNotExist());
    }

    @Test
    void tamperedTokenIsRejected() throws Exception {
        String token = login("amit.patil@ex.com", "Emp1@1234");
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token + "x")))
                .andExpect(status().isUnauthorized());
    }

    /** The demo routes are gated by role; the legacy roles still work, the prototype roles get no special access. */
    @Test
    void roleGating() throws Exception {
        String employee = login("amit.patil@ex.com", "Emp1@1234");
        String admin = login("rohit.deshmukh@ex.com", "Admin@1234");
        String approver = tokenForLegacyUser("legacy.approver@ex.com", Role.APPROVER);
        String storeKeeper = tokenForLegacyUser("legacy.store@ex.com", Role.STORE_KEEPER);

        expect("/api/demo/user", employee, 200);
        expect("/api/demo/admin", employee, 403);
        expect("/api/demo/admin", admin, 200);
        expect("/api/demo/approver", approver, 200);
        expect("/api/demo/approver", storeKeeper, 403);
        expect("/api/demo/approver", admin, 200);
        expect("/api/demo/store", storeKeeper, 200);
        expect("/api/demo/store", approver, 403);
        expect("/api/demo/store", employee, 403);
    }

    private String tokenForLegacyUser(String email, Role role) throws Exception {
        if (!userRepository.existsByEmailIgnoreCase(email)) {
            userRepository.save(new User(email, passwordEncoder.encode("Legacy@1234"), "Legacy User", role));
        }
        return login(email, "Legacy@1234");
    }

    private void expect(String path, String token, int expectedStatus) throws Exception {
        mvc.perform(get(path).header("Authorization", bearer(token))).andExpect(status().is(expectedStatus));
    }
}
