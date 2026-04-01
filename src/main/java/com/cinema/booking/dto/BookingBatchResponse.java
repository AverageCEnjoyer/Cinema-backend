package com.cinema.booking.dto;

import java.math.BigDecimal;
import java.util.List;

public record BookingBatchResponse(
        List<Long> bookingIds,
        String paymentIntentId,
        String clientSecret,
        BigDecimal totalAmount
) {
}
