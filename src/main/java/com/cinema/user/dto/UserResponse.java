package com.cinema.user.dto;

import com.cinema.user.Role;

import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        String googleId,
        boolean active,
        OffsetDateTime createdAt
) {
}
