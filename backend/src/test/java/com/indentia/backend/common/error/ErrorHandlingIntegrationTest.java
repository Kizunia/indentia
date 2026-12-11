package com.indentia.backend.common.error;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.indentia.backend.SeededIntegrationTest;
import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The error model end to end: shape, codes, request id, strict JSON (ADR 0009, rules R10 and R11). */
class ErrorHandlingIntegrationTest extends SeededIntegrationTest {

    @Test
    void missingTokenIsUnauthenticatedWithTheCatalogueTexts() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.title").value("Not signed in"))
                .andExpect(jsonPath("$.detail").value("You are not signed in. Please sign in and try again."))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.instance").value("/api/auth/me"))
                .andExpect(jsonPath("$.requestId").isNotEmpty());
    }

    @Test
    void wrongRoleIsForbiddenWithTheCatalogueTexts() throws Exception {
        String employee = login("amit.patil@ex.com", "Emp1@1234");
        mvc.perform(get("/api/admin/anything").header("Authorization", bearer(employee)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.title").value("Not allowed"))
                .andExpect(jsonPath("$.detail").value("You do not have permission to do this."));
    }

    @Test
    void unknownRouteIsNotFound() throws Exception {
        String admin = login("rohit.deshmukh@ex.com", "Admin@1234");
        mvc.perform(get("/api/does-not-exist").header("Authorization", bearer(admin)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("We could not find what you were looking for."));
    }

    @Test
    void unknownJsonFieldsAreRejected() throws Exception {
        // R10: a client cannot send fields the API does not define, e.g. to forge a status or an author.
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@b.com\",\"password\":\"x\",\"status\":\"SUBMITTED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.title").value("Please check the form"))
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    @Test
    void malformedJsonIsAValidationErrorWithoutLeakingParserText() throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andReturn();
        assertThat(result.getResponse().getContentAsString())
                .doesNotContain("Unexpected")
                .doesNotContain("JsonParse");
    }

    @Test
    void wrongMethodDoesNotLeakAFrameworkError() throws Exception {
        mvc.perform(get("/api/auth/login"))
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.requestId").exists());
    }

    @Test
    void aSaneRequestIdIsEchoedInTheHeaderAndTheBody() throws Exception {
        mvc.perform(get("/api/auth/me").header("X-Request-Id", "ref-12345"))
                .andExpect(header().string("X-Request-Id", "ref-12345"))
                .andExpect(jsonPath("$.requestId").value("ref-12345"));
    }

    @Test
    void aRequestIdIsCreatedWhenNoneIsSentAndSuccessfulResponsesHaveOneToo() throws Exception {
        MvcResult result =
                mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andReturn();
        assertThat(result.getResponse().getHeader("X-Request-Id")).hasSize(36);
    }

    @Test
    void aSuspiciousRequestIdIsReplaced() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/me").header("X-Request-Id", "bad id with spaces"))
                .andReturn();
        String header = result.getResponse().getHeader("X-Request-Id");
        assertThat(header).isNotEqualTo("bad id with spaces").hasSize(36);
        assertThat((String) JsonPath.read(result.getResponse().getContentAsString(), "$.requestId"))
                .isEqualTo(header);
    }
}
