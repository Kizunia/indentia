package com.indentia.backend.auth.dev;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.indentia.backend.SeededIntegrationTest;
import com.jayway.jsonpath.JsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The dev "Signed in as" switcher, in the test profile (the prod profile is covered separately). */
class DevSessionIntegrationTest extends SeededIntegrationTest {

    @Test
    void listsTheSixDevUsersAndDefaultsToTheAdmin() throws Exception {
        mvc.perform(get("/api/dev/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users.length()").value(6))
                .andExpect(jsonPath("$.users[0].id").value("dev-emp-1"))
                .andExpect(jsonPath("$.users[0].name").value("Dev Employee (Dept 1)"))
                .andExpect(jsonPath("$.currentUserId").value("dev-admin"));
    }

    @Test
    void reportsTheCallersUserWhenATokenIsSent() throws Exception {
        String token = login("sneha.joshi@ex.com", "Head1@1234");
        mvc.perform(get("/api/dev/session").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentUserId").value("dev-head-1"));
    }

    @Test
    void signsInAsADevUserWithoutAPassword() throws Exception {
        String body = mvc.perform(post("/api/dev/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"dev-emp-2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");

        mvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("neha.kulkarni@ex.com"))
                .andExpect(jsonPath("$.role").value("DEPARTMENT_EMPLOYEE"));
    }

    @Test
    void unknownDevUserIsAValidationError() throws Exception {
        mvc.perform(post("/api/dev/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"dev-nobody\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.userId").value("Select a valid user."));
    }

    @Test
    void blankUserIdIsRejected() throws Exception {
        mvc.perform(post("/api/dev/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.userId").exists());
    }
}
