package com.cinehub.backend.dto.admin;

import com.cinehub.backend.model.enums.Role;

import java.time.LocalDateTime;

public record UserSummaryResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        boolean enabled,
        boolean emailVerified,
        LocalDateTime createdAt
) {
}

