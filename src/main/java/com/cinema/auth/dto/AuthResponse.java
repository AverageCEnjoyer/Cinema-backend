package com.cinema.auth.dto;

import com.cinema.user.Role;

public record AuthResponse(
        String accessToken,
        long accessTokenExpiresInSeconds,
        String refreshToken,
        long refreshTokenExpiresInSeconds,
        Long userId,
        String email,
        Role role
) {
}
