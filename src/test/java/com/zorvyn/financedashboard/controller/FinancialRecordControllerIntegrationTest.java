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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FinancialRecordControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FinancialRecordRepository recordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long recordId;

    @BeforeEach
    void setup() {
        recordRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Admin");
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin = userRepository.save(admin);

        FinancialRecord record = new FinancialRecord();
        record.setAmount(new BigDecimal("500.00"));
        record.setType(TransactionType.EXPENSE);
        record.setCategory("Food");
        record.setDate(LocalDate.now().minusDays(1));
        record.setDescription("Groceries");
        record.setCreatedBy(admin);
        recordId = recordRepository.save(record).getId();
    }

    @Test
    void shouldSoftDeleteRecordAndHideItFromFetch() throws Exception {
        String token = loginAndGetToken("admin", "admin123");

        mockMvc.perform(delete("/api/records/{id}", recordId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/records/{id}", recordId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
