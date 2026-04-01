package com.cinema.movie.dto;

import com.cinema.review.dto.ReviewResponse;

import java.util.List;

public record MovieDetailsResponse(
        Long id,
        String title,
        String description,
        Integer duration,
        String genre,
        String posterUrl,
        String rating,
        List<ReviewResponse> reviews
) {
}
