package com.cinema.staff.dto;

import jakarta.validation.constraints.NotNull;

public record WalkInBookingRequest(
        @NotNull Long userId,
        @NotNull Long showingId,
        @NotNull Long seatId
) {
}
