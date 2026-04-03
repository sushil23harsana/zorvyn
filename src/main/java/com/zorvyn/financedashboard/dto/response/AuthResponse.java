package com.zorvyn.financedashboard.dto.response;

import com.zorvyn.financedashboard.enums.Role;

public record AuthResponse(
        String token,
        String username,
        Role role,
        long expiresIn
) {
}
