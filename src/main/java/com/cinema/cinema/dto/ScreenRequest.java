package com.cinema.cinema.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ScreenRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer totalSeats,
        @NotNull Long cinemaId
) {
}
