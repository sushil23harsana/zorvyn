package com.zorvyn.financedashboard.dto.response;

import java.math.BigDecimal;

public record MonthlyTrendResponse(
        int year,
        int month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal net
) {
}
