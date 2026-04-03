package com.zorvyn.financedashboard.service;

import com.zorvyn.financedashboard.dto.response.CategorySummaryResponse;
import com.zorvyn.financedashboard.dto.response.DashboardSummaryResponse;
import com.zorvyn.financedashboard.dto.response.MonthlyTrendResponse;
import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.enums.TransactionType;
import com.zorvyn.financedashboard.repository.FinancialRecordRepository;
import com.zorvyn.financedashboard.util.MapperUtil;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final CurrentUserService currentUserService;

    public DashboardService(FinancialRecordRepository recordRepository, CurrentUserService currentUserService) {
        this.recordRepository = recordRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        List<FinancialRecord> records = recordRepository.findAllByDeletedFalse();
        BigDecimal income = records.stream()
                .filter(record -> record.getType() == TransactionType.INCOME)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = records.stream()
                .filter(record -> record.getType() == TransactionType.EXPENSE)
                .map(FinancialRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardSummaryResponse(income, expense, income.subtract(expense), records.size());
    }

    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> getCategorySummary() {
        Map<String, CategoryAggregation> grouped = new LinkedHashMap<>();
        for (FinancialRecord record : recordRepository.findAllByDeletedFalse()) {
            String key = record.getCategory() + "|" + record.getType().name();
            grouped.computeIfAbsent(key, ignored -> new CategoryAggregation(record.getCategory(), record.getType()))
                    .add(record.getAmount());
        }
        return grouped.values().stream()
                .sorted(Comparator.comparing(CategoryAggregation::category).thenComparing(value -> value.type().name()))
                .map(CategoryAggregation::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MonthlyTrendResponse> getMonthlyTrends() {
        List<FinancialRecord> records = recordRepository.findAllByDeletedFalse();
        Map<YearMonth, TrendAggregation> grouped = new LinkedHashMap<>();
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        for (int index = 0; index < 12; index++) {
            grouped.put(currentMonth.minusMonths(index), new TrendAggregation());
        }
        for (FinancialRecord record : records) {
            YearMonth yearMonth = YearMonth.from(record.getDate());
            TrendAggregation aggregation = grouped.get(yearMonth);
            if (aggregation != null) {
                aggregation.add(record.getType(), record.getAmount());
            }
        }
        List<MonthlyTrendResponse> responses = new ArrayList<>();
        grouped.entrySet().stream()
                .sorted(Map.Entry.<YearMonth, TrendAggregation>comparingByKey().reversed())
                .forEach(entry -> responses.add(entry.getValue().toResponse(entry.getKey())));
        return responses;
    }

    @Transactional(readOnly = true)
    public List<?> getRecentActivity(int limit) {
        if (limit < 1 || limit > 50) {
            throw new IllegalArgumentException("Limit must be between 1 and 50");
        }
        Role role = currentUserService.getCurrentRole();
        List<FinancialRecord> records = recordRepository.findRecentActive(PageRequest.of(0, limit));
        if (role == Role.VIEWER) {
            return records.stream().map(MapperUtil::toRecordSummary).toList();
        }
        return records.stream().map(MapperUtil::toRecordResponse).toList();
    }

    private static final class CategoryAggregation {
        private final String category;
        private final TransactionType type;
        private BigDecimal total = BigDecimal.ZERO;
        private long count;

        private CategoryAggregation(String category, TransactionType type) {
            this.category = category;
            this.type = type;
        }

        private void add(BigDecimal amount) {
            total = total.add(amount);
            count++;
        }

        private String category() {
            return category;
        }

        private TransactionType type() {
            return type;
        }

        private CategorySummaryResponse toResponse() {
            return new CategorySummaryResponse(category, type, total, count);
        }
    }

    private static final class TrendAggregation {
        private BigDecimal income = BigDecimal.ZERO;
        private BigDecimal expense = BigDecimal.ZERO;

        private void add(TransactionType type, BigDecimal amount) {
            if (type == TransactionType.INCOME) {
                income = income.add(amount);
            } else {
                expense = expense.add(amount);
            }
        }

        private MonthlyTrendResponse toResponse(YearMonth yearMonth) {
            return new MonthlyTrendResponse(
                    yearMonth.getYear(),
                    yearMonth.getMonthValue(),
                    income,
                    expense,
                    income.subtract(expense)
            );
        }
    }
}
