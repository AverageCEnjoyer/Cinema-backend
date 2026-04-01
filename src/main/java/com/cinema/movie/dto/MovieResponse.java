package com.cinema.movie.dto;

public record MovieResponse(
        Long id,
        String title,
        String description,
        Integer duration,
        String genre,
        String posterUrl,
        String rating
) {
}
