package com.cinema.review.dto;

import java.time.OffsetDateTime;

public record ReviewResponse(
        Long id,
        Long userId,
        String userName,
        Long movieId,
        Long bookingId,
        Integer rating,
        String comment,
        OffsetDateTime createdAt
) {
}
