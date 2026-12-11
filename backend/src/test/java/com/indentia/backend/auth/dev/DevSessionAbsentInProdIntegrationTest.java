package com.indentia.backend.auth.dev;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.indentia.backend.TestcontainersConfiguration;
import com.indentia.backend.user.seed.DemoUserSeeder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Phase 1 exit gate: under the {@code prod} profile there is no dev session and no sample data, even when
 * seeding is switched on by mistake. Only {@code prod} is active (the {@code test} profile would switch the dev
 * beans on). The properties below stand in for the environment variables application-prod.yml requires; the
 * Testcontainers connection takes precedence over the datasource URL.
 */
@SpringBootTest(
        properties = {
            "DB_URL=jdbc:postgresql://unused:5432/unused",
            "DB_USERNAME=unused",
            "DB_PASSWORD=unused",
            "app.jwt.secret=dGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQ=",
            "app.seed.enabled=true"
        })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("prod")
class DevSessionAbsentInProdIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ApplicationContext context;

    @Test
    void getAnswers404() throws Exception {
        mvc.perform(get("/api/dev/session"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void postAnswers404() throws Exception {
        mvc.perform(post("/api/dev/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"dev-admin\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void noSeederBeansExist() {
        assertThat(context.getBeansOfType(DemoUserSeeder.class)).isEmpty();
        assertThat(context.getBeanNamesForType(org.springframework.boot.ApplicationRunner.class))
                .noneMatch(name -> name.toLowerCase().contains("seeder"));
    }
}
