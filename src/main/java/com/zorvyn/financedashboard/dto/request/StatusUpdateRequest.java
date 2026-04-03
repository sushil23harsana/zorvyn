package com.zorvyn.financedashboard.dto.request;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull Boolean active
) {
}
