package com.zorvyn.financedashboard.controller;

import com.zorvyn.financedashboard.AbstractIntegrationTest;
import com.zorvyn.financedashboard.dto.request.RegisterRequest;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.repository.FinancialRecordRepository;
import com.zorvyn.financedashboard.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FinancialRecordRepository recordRepository;

    @BeforeEach
    void setup() {
        recordRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterViewerByDefault() throws Exception {
        RegisterRequest request = new RegisterRequest("newviewer", "newviewer@example.com", "secret123", "New Viewer", null);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role", is("VIEWER")));
    }

    @Test
    void shouldRejectAdminRegistrationWithoutAdminAuth() throws Exception {
        RegisterRequest request = new RegisterRequest("boss", "boss@example.com", "secret123", "Boss User", Role.ADMIN);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {
        User user = new User();
        user.setUsername("viewer");
        user.setEmail("viewer@example.com");
        user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("viewer123"));
        user.setFullName("Viewer");
        user.setRole(Role.VIEWER);
        user.setActive(true);
        userRepository.save(user);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new com.zorvyn.financedashboard.dto.request.LoginRequest("viewer", "viewer123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role", is("VIEWER")));
    }
}
