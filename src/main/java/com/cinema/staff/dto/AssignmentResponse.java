package com.cinema.staff.dto;

import com.cinema.staff.StaffTask;

import java.time.OffsetDateTime;

public record AssignmentResponse(
        Long id,
        Long staffId,
        String staffEmail,
        Long cinemaId,
        String cinemaName,
        StaffTask task,
        OffsetDateTime shiftStart,
        OffsetDateTime shiftEnd
) {
}
