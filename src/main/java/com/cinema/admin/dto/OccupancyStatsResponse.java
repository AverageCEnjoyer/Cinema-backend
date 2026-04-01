package com.cinema.admin.dto;

public record OccupancyStatsResponse(
        Long showingId,
        String movieTitle,
        String cinemaName,
        String screenName,
        int seatsSold,
        int totalSeats,
        double occupancyRate
) {
}
