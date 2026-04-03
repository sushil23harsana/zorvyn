package com.zorvyn.financedashboard.dto.response;

import com.zorvyn.financedashboard.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordSummaryResponse(
        BigDecimal amount,
        TransactionType type,
        String category,
        LocalDate date
) {
}
