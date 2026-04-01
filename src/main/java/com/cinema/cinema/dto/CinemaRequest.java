package com.cinema.cinema.dto;

import jakarta.validation.constraints.NotBlank;

public record CinemaRequest(
        @NotBlank String name,
        @NotBlank String city,
        @NotBlank String address,
        @NotBlank String phone
) {
}
