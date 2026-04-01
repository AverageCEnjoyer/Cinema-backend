package com.cinema.admin.dto;

import com.cinema.staff.dto.AssignmentResponse;

import java.util.List;

public record StaffAdminResponse(
        Long id,
        String name,
        String email,
        boolean active,
        List<AssignmentResponse> assignments
) {
}
