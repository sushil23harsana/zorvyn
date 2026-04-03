package com.zorvyn.financedashboard.specification;

import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.enums.TransactionType;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class FinancialRecordSpecification {

    private FinancialRecordSpecification() {
    }

    public static Specification<FinancialRecord> filter(
            TransactionType type,
            String category,
            LocalDate startDate,
            LocalDate endDate,
            String search
    ) {
        return activeOnly()
                .and(hasType(type))
                .and(hasCategory(category))
                .and(dateOnOrAfter(startDate))
                .and(dateOnOrBefore(endDate))
                .and(matchesSearch(search));
    }

    private static Specification<FinancialRecord> activeOnly() {
        return (root, query, builder) -> builder.isFalse(root.get("deleted"));
    }

    private static Specification<FinancialRecord> hasType(TransactionType type) {
        return (root, query, builder) -> type == null ? null : builder.equal(root.get("type"), type);
    }

    private static Specification<FinancialRecord> hasCategory(String category) {
        return (root, query, builder) -> category == null || category.isBlank()
                ? null
                : builder.equal(builder.lower(root.get("category")), category.trim().toLowerCase());
    }

    private static Specification<FinancialRecord> dateOnOrAfter(LocalDate startDate) {
        return (root, query, builder) -> startDate == null ? null : builder.greaterThanOrEqualTo(root.get("date"), startDate);
    }

    private static Specification<FinancialRecord> dateOnOrBefore(LocalDate endDate) {
        return (root, query, builder) -> endDate == null ? null : builder.lessThanOrEqualTo(root.get("date"), endDate);
    }

    private static Specification<FinancialRecord> matchesSearch(String search) {
        return (root, query, builder) -> {
            if (search == null || search.isBlank()) {
                return null;
            }
            String pattern = "%" + search.trim().toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("category")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            );
        };
    }
}
