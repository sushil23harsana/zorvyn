package com.zorvyn.financedashboard.controller;

import com.zorvyn.financedashboard.AbstractIntegrationTest;
import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.enums.TransactionType;
import com.zorvyn.financedashboard.repository.FinancialRecordRepository;
import com.zorvyn.financedashboard.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DashboardControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        recordRepository.deleteAll();
        userRepository.deleteAll();

        User viewer = new User();
        viewer.setUsername("viewer");
        viewer.setEmail("viewer@example.com");
        viewer.setPassword(passwordEncoder.encode("viewer123"));
        viewer.setFullName("Viewer");
        viewer.setRole(Role.VIEWER);
        viewer.setActive(true);
        userRepository.save(viewer);

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Admin");
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin = userRepository.save(admin);

        FinancialRecord record = new FinancialRecord();
        record.setAmount(new BigDecimal("2500.00"));
        record.setType(TransactionType.INCOME);
        record.setCategory("Salary");
        record.setDate(LocalDate.now().minusDays(2));
        record.setDescription("Monthly salary");
        record.setCreatedBy(admin);
        recordRepository.save(record);
    }

    @Test
    void shouldReturnSummarizedRecentActivityForViewer() throws Exception {
        String token = loginAndGetToken("viewer", "viewer123");

        mockMvc.perform(get("/api/dashboard/recent-activity")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].amount").value(2500.00))
                .andExpect(jsonPath("$.data[0].category").value("Salary"))
                .andExpect(jsonPath("$.data[0].description").doesNotExist());
    }
}
