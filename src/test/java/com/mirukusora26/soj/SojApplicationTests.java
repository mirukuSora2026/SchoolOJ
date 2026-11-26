package com.mirukusora26.soj;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties =
        "spring.datasource.url=${SOJ_TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/soj_test}")
@AutoConfigureMockMvc
@Transactional
class SojApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserDetailsService users;

    private static final String PROBLEM = """
            {"title":"%s","explanation":"두 수의 합","testcases":[
                {"input":"1 2","expected":"3"},
                {"input":"4 5","expected":"9"}
            ]}
            """;

    private UserDetails account(String role) {
        String name = UUID.randomUUID().toString().substring(0, 6);
        jdbc.update("INSERT INTO users (name, password_hash, role) VALUES (?, ?, ?)",
                name, "test-fixture", role);
        return users.loadUserByUsername(name);
    }

    @Test
    void teacherCreatesProblemWithBothTestcases() throws Exception {
        UserDetails teacher = account("TEACHER");
        String title = "A+B " + UUID.randomUUID();
        var created = mvc.perform(post("/api/problems").with(user(teacher)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(PROBLEM.formatted(title)))
                .andExpect(status().isCreated());
        Long id = jdbc.queryForObject("SELECT id FROM problems WHERE problem_title = ?", Long.class, title);
        created.andExpect(jsonPath("$.id").value(equalTo(id), Long.class));
        assertThat(jdbc.query("SELECT input, expected_out FROM testcases WHERE problem_id = ? ORDER BY id",
                (row, index) -> List.of(row.getString(1), row.getString(2)), id))
                .containsExactly(List.of("1 2", "3"), List.of("4 5", "9"));
        mvc.perform(get("/api/problems/{id}", id).with(user(teacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problemTitle").value(title));
    }

    @Test
    void studentCannotCreateProblem() throws Exception {
        String title = "학생 요청 " + UUID.randomUUID();
        mvc.perform(post("/api/problems/").with(user(account("STUDENT"))).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(PROBLEM.formatted(title)))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM problems WHERE problem_title = ?", Long.class, title))
                .isZero();
    }

    @Test
    void invalidRequestAndMissingProblemUseClientErrorStatuses() throws Exception {
        UserDetails teacher = account("TEACHER");
        mvc.perform(post("/api/problems").with(user(teacher)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"A+B\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/problems/-1").with(user(teacher))).andExpect(status().isNotFound());
    }
}
