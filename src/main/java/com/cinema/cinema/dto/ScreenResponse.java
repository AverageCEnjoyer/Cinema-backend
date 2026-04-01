package com.cinema.cinema.dto;

public record ScreenResponse(
        Long id,
        String name,
        Integer totalSeats,
        Long cinemaId,
        String cinemaName
) {
}
