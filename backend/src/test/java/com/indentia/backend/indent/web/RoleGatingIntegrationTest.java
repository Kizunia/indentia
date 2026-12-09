package com.indentia.backend.indent.web;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RoleGatingIntegrationTest extends ApiIntegrationTest {

    /** Real endpoints are gated by the permission matrix: Purchase cannot create, Admin can. */
    @Test
    void roleGating() throws Exception {
        String purchase = login("soham.kale@ex.com", "Purchase@1234");
        String admin = login("rohit.deshmukh@ex.com", "Admin@1234");
        String employee = login("amit.patil@ex.com", "Emp1@1234");

        String meta = mvc.perform(get("/api/meta").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String items = mvc.perform(get("/api/items").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String body = """
                {"indentTypeId":%s,"departmentId":%s,"items":[{"itemId":%s,"requiredQuantity":"2",
                "unit":"%s","requiredDate":"%s"}]}""".formatted(
                        JsonPath.read(meta, "$.indentTypes[0].id"),
                        JsonPath.read(meta, "$.departments[0].id"),
                        JsonPath.read(items, "$.items[0].id"),
                        JsonPath.read(meta, "$.units[0]"),
                        JsonPath.read(meta, "$.settings.today"));

        mvc.perform(post("/api/indents")
                        .header("Authorization", bearer(purchase))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(post("/api/indents")
                        .header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
        // The admin-only route group has no controller yet; an employee is turned away before routing.
        mvc.perform(get("/api/admin/anything").header("Authorization", bearer(employee)))
                .andExpect(status().isForbidden());
    }
}
