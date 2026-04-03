package com.zorvyn.financedashboard.dto.request;

import com.zorvyn.financedashboard.enums.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(
        @NotNull Role role
) {
}
