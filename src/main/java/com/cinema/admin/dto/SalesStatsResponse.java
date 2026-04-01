package com.cinema.admin.dto;

import java.math.BigDecimal;

public record SalesStatsResponse(
        long totalTicketsSold,
        BigDecimal totalRevenue,
        long paidBookings,
        long refundedBookings
) {
}
