package com.zorvyn.financedashboard.config;

import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.enums.TransactionType;
import com.zorvyn.financedashboard.repository.FinancialRecordRepository;
import com.zorvyn.financedashboard.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
            UserRepository userRepository,
            FinancialRecordRepository recordRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User admin = createUser(userRepository, passwordEncoder, "admin", "admin@example.com", "admin123", "System Admin", Role.ADMIN);
            createUser(userRepository, passwordEncoder, "analyst", "analyst@example.com", "analyst123", "Data Analyst", Role.ANALYST);
            createUser(userRepository, passwordEncoder, "viewer", "viewer@example.com", "viewer123", "Dashboard Viewer", Role.VIEWER);

            if (recordRepository.count() == 0) {
                seedFinancialRecords(recordRepository, admin);
            }
        };
    }

    private User createUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String username,
            String email,
            String password,
            String fullName,
            Role role
    ) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private void seedFinancialRecords(FinancialRecordRepository recordRepository, User admin) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        List<String> categories = List.of(
                "Salary", "Freelance", "Investment", "Rent", "Food",
                "Transport", "Utilities", "Entertainment", "Healthcare", "Education"
        );
        List<BigDecimal> amounts = List.of(
                new BigDecimal("7500.00"), new BigDecimal("1200.00"), new BigDecimal("450.00"), new BigDecimal("1800.00"),
                new BigDecimal("95.50"), new BigDecimal("45.20"), new BigDecimal("130.75"), new BigDecimal("220.00"),
                new BigDecimal("180.40"), new BigDecimal("520.00"), new BigDecimal("82.15"), new BigDecimal("66.90")
        );
        List<String> descriptions = List.of(
                "Monthly salary credit",
                "Client design project payout",
                "Dividend payout from index fund",
                "Apartment rent payment",
                "Weekly grocery purchase",
                "Metro card recharge",
                "Electricity and water bill",
                "Streaming and movie night",
                "Routine health check-up",
                "Online certification fee",
                "Lunch with client",
                "Taxi ride to airport"
        );

        for (int index = 0; index < 30; index++) {
            FinancialRecord record = new FinancialRecord();
            TransactionType type = index % 3 == 0 ? TransactionType.INCOME : TransactionType.EXPENSE;
            record.setAmount(amounts.get(index % amounts.size()));
            record.setType(type);
            record.setCategory(categories.get(index % categories.size()));
            record.setDate(today.minusDays(index * 5L));
            record.setDescription(descriptions.get(index % descriptions.size()));
            record.setCreatedBy(admin);
            recordRepository.save(record);
        }
    }
}
