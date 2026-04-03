package com.zorvyn.financedashboard.dto.response;

import com.zorvyn.financedashboard.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RecordResponse(
        Long id,
        BigDecimal amount,
        TransactionType type,
        String category,
        LocalDate date,
        String description,
        String createdBy,
        String updatedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
