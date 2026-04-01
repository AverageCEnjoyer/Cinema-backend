package com.cinema.showing.dto;

import com.cinema.showing.ShowingStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ShowingResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long screenId,
        String screenName,
        Long cinemaId,
        String cinemaName,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        BigDecimal pricePerSeat,
        ShowingStatus status
) {
}
