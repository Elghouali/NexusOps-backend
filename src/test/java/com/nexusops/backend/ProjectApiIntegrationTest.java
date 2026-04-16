package com.nexusops.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexusops.backend.modules.project.entity.Project;
import com.nexusops.backend.security.jwt.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// These static imports make the testing code read like English
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class ProjectApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // This is our "Automated Postman"

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper; // Converts Java objects to JSON

    private String validToken;

    @BeforeEach
    void setUp() {
        // Before every test runs, we generate a fresh JWT for Client Alpha
        validToken = "Bearer " + jwtUtil.generateToken("admin@alpha.com", "client-alpha", "ADMIN");
    }

    @Test
    void testCreateProject_ShouldReturn200AndSaveTenantId() throws Exception {
        // 1. Prepare the payload
        Project newProject = new Project();
        newProject.setName("Automated Test Portal");
        newProject.setStatus("IN_DEVELOPMENT");
        newProject.setGithubRepoUrl("https://github.com/client-alpha/auto-portal");

        // 2. Perform the POST request
        mockMvc.perform(post("/api/projects")
                        .header("Authorization", validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))

                // 3. Assert the expected results
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Automated Test Portal"))
                .andExpect(jsonPath("$.tenantId").value("client-alpha")) // Proves the Gatekeeper worked!
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void testGetProjects_WithoutToken_ShouldReturn403Forbidden() throws Exception {
        // Performing a GET request but purposely forgetting the token
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetProjects_WithToken_ShouldReturn200() throws Exception {
        // Performing a GET request with a valid token
        mockMvc.perform(get("/api/projects")
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray()); // Expecting an array of projects
    }
}
