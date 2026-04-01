package com.cinema.resale.dto;

import com.cinema.resale.ResaleStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ResaleResponse(
        Long id,
        Long bookingId,
        Long showingId,
        String movieTitle,
        String cinemaName,
        String screenName,
        String seatLabel,
        String sellerEmail,
        BigDecimal refundAmount,
        ResaleStatus status,
        OffsetDateTime listedAt,
        OffsetDateTime soldAt
) {
}
