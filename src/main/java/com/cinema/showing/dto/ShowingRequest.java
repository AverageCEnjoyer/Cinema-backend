package com.cinema.showing.dto;

import com.cinema.showing.ShowingStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ShowingRequest(
        @NotNull Long movieId,
        @NotNull Long screenId,
        @NotNull @Future OffsetDateTime startTime,
        @NotNull OffsetDateTime endTime,
        @NotNull @DecimalMin("0.01") BigDecimal pricePerSeat,
        @NotNull ShowingStatus status
) {
}
