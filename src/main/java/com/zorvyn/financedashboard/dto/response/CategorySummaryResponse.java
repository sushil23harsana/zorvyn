package com.zorvyn.financedashboard.dto.response;

import com.zorvyn.financedashboard.enums.TransactionType;
import java.math.BigDecimal;

public record CategorySummaryResponse(
        String category,
        TransactionType type,
        BigDecimal total,
        long count
) {
}
