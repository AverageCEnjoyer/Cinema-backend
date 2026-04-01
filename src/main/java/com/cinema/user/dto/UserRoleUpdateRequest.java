package com.cinema.user.dto;

import com.cinema.user.Role;
import jakarta.validation.constraints.NotNull;

public record UserRoleUpdateRequest(@NotNull Role role) {
}
