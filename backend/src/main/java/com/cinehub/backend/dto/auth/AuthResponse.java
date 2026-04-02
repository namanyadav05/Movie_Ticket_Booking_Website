package com.cinehub.backend.dto.auth;

import com.cinehub.backend.model.enums.Role;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String firstName,
        String lastName,
        String email,
        Role role
) {
}

