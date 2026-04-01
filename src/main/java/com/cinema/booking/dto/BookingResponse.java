package com.cinema.booking.dto;

import com.cinema.booking.BookingStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BookingResponse(
        Long id,
        Long showingId,
        String movieTitle,
        Long seatId,
        String seatLabel,
        BookingStatus status,
        BigDecimal price,
        String qrCodeUrl,
        boolean validated,
        OffsetDateTime createdAt
) {
}
