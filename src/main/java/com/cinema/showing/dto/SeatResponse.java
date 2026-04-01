package com.cinema.showing.dto;

import com.cinema.showing.SeatType;

public record SeatResponse(
        Long id,
        String row,
        Integer number,
        SeatType type,
        boolean available
) {
}
