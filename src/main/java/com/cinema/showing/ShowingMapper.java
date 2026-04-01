package com.cinema.showing;

import com.cinema.showing.dto.ShowingResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShowingMapper {

    @Mapping(target = "movieId", source = "movie.id")
    @Mapping(target = "movieTitle", source = "movie.title")
    @Mapping(target = "screenId", source = "screen.id")
    @Mapping(target = "screenName", source = "screen.name")
    @Mapping(target = "cinemaId", source = "screen.cinema.id")
    @Mapping(target = "cinemaName", source = "screen.cinema.name")
    ShowingResponse toResponse(Showing showing);
}
