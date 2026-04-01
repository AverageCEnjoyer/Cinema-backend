package com.cinema.staff.dto;

import com.cinema.staff.StaffTask;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record AssignmentRequest(
        @NotNull Long cinemaId,
        @NotNull StaffTask task,
        @NotNull @Future OffsetDateTime shiftStart,
        @NotNull @Future OffsetDateTime shiftEnd
) {
}
