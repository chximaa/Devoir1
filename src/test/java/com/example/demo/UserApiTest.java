package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:user_api")
@AutoConfigureMockMvc
class UserApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void userLifecycle() throws Exception {
        String body = """
                {"firstName":"Ada","lastName":"Lovelace","email":"ada@example.org"}
                """;
        var response = mvc.perform(post("/users").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andReturn().getResponse();
        String path = "/users/" + mapper.readTree(response.getContentAsString()).get("id").asString();
        mvc.perform(post("/users").contentType("application/json").content(body))
                .andExpect(status().isConflict());
        mvc.perform(get("/users")).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].email").doesNotExist());
        mvc.perform(patch(path).contentType("application/json").content("{\"firstName\":\"Grace\"}"))
                .andExpect(status().isOk());
        mvc.perform(get(path)).andExpect(jsonPath("$.firstName").value("Grace"))
                .andExpect(jsonPath("$.lastName").value("Lovelace"));
        mvc.perform(delete(path)).andExpect(status().isOk());
        mvc.perform(get(path)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        mvc.perform(get("/users?page=0")).andExpect(status().isBadRequest());
        mvc.perform(post("/users").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }
}
