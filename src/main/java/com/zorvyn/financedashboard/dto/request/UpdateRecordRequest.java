package com.zorvyn.financedashboard.dto.request;

import com.zorvyn.financedashboard.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateRecordRequest(
        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,
        @NotNull
        TransactionType type,
        @NotBlank
        String category,
        @NotNull
        @PastOrPresent
        LocalDate date,
        String description
) {
}
