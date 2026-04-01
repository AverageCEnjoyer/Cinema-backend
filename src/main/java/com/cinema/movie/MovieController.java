package com.cinema.movie;

import com.cinema.common.dto.PageResponse;
import com.cinema.movie.dto.MovieDetailsResponse;
import com.cinema.movie.dto.MovieResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public PageResponse<MovieResponse> list(Pageable pageable) {
        return movieService.list(pageable);
    }

    @GetMapping("/{id}")
    public MovieDetailsResponse details(@PathVariable Long id) {
        return movieService.getDetails(id);
    }
}
