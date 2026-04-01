package com.cinema.movie.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MovieRequest(
        @NotBlank String title,
        String description,
        @NotNull @Min(1) Integer duration,
        @NotBlank String genre,
        String posterUrl,
        @NotBlank String rating
) {
}
