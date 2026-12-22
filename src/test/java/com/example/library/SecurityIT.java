package com.example.library;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import org.springframework.test.context.ActiveProfiles;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class SecurityIT extends Database {
    @Autowired MockMvc mvc;

    @Test void verifiesCredentials() throws Exception {
        mvc.perform(get("/api/books")).andExpect(status().isOk());
        mvc.perform(post("/api/authors").header("X-Library", "1")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/authors").with(httpBasic("desk", "demo")).header("X-Library", "1")
            .contentType("application/json").content("{\"name\":\"A\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/authors").with(httpBasic("desk", "demo")).header("X-Library", "1")
            .contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }

    @Test void enforcesRolesAndOwnership() throws Exception {
        mvc.perform(get("/api/loans").with(httpBasic("sam", "demo"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/loans").with(httpBasic("desk", "demo"))).andExpect(status().isOk());
        mvc.perform(post("/api/authors").with(httpBasic("sam", "demo")).header("X-Library","1"))
            .andExpect(status().isForbidden());
    }
}
