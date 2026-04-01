package com.cinema.cinema;

import com.cinema.cinema.dto.CinemaResponse;
import com.cinema.cinema.dto.ScreenResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CinemaMapper {

    CinemaResponse toResponse(Cinema cinema);

    @Mapping(target = "cinemaId", source = "cinema.id")
    @Mapping(target = "cinemaName", source = "cinema.name")
    ScreenResponse toResponse(Screen screen);
}
