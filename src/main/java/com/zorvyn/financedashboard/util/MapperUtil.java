package com.zorvyn.financedashboard.util;

import com.zorvyn.financedashboard.dto.response.RecordResponse;
import com.zorvyn.financedashboard.dto.response.RecordSummaryResponse;
import com.zorvyn.financedashboard.dto.response.UserResponse;
import com.zorvyn.financedashboard.entity.FinancialRecord;
import com.zorvyn.financedashboard.entity.User;

public final class MapperUtil {

    private MapperUtil() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static RecordResponse toRecordResponse(FinancialRecord record) {
        return new RecordResponse(
                record.getId(),
                record.getAmount(),
                record.getType(),
                record.getCategory(),
                record.getDate(),
                record.getDescription(),
                record.getCreatedBy().getUsername(),
                record.getUpdatedBy() != null ? record.getUpdatedBy().getUsername() : null,
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    public static RecordSummaryResponse toRecordSummary(FinancialRecord record) {
        return new RecordSummaryResponse(
                record.getAmount(),
                record.getType(),
                record.getCategory(),
                record.getDate()
        );
    }
}
