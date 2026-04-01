package com.cinema.cinema.dto;

public record CinemaResponse(
        Long id,
        String name,
        String city,
        String address,
        String phone
) {
}
