package com.indentia.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.indentia.backend.TestcontainersConfiguration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class ApiDocsIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void openApiSpecIsPublicAndDescribesBearerAuth() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Indentia API"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme")
                        .value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/api/auth/me'].get").exists());
    }

    @Test
    void indentItemStockAndMetaEndpointsAreDocumented() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/meta'].get").exists())
                .andExpect(jsonPath("$.paths['/api/indents'].get").exists())
                .andExpect(jsonPath("$.paths['/api/indents'].post").exists())
                .andExpect(jsonPath("$.paths['/api/indents/creators'].get").exists())
                .andExpect(jsonPath("$.paths['/api/indents/next-number'].get").exists())
                .andExpect(
                        jsonPath("$.paths['/api/indents/{indentNumber}'].get").exists())
                .andExpect(
                        jsonPath("$.paths['/api/indents/{indentNumber}'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/indents/{indentNumber}'].delete")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/indents/{indentNumber}/items'].post")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/indents/{indentNumber}/items/{lineId}'].patch")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/indents/{indentNumber}/items/{lineId}'].delete")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/indents/{indentNumber}/submit'].post")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/indents/export'].post").exists())
                .andExpect(jsonPath("$.paths['/api/items'].get").exists())
                .andExpect(jsonPath("$.paths['/api/stock'].get").exists())
                .andExpect(jsonPath("$.paths['/api/me'].get").exists());
    }

    @Test
    void swaggerUiIsPublic() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
