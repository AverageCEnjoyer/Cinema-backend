package com.cinema.movie;

import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.movie.dto.MovieDetailsResponse;
import com.cinema.movie.dto.MovieRequest;
import com.cinema.movie.dto.MovieResponse;
import com.cinema.review.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;
    private final ReviewService reviewService;

    public PageResponse<MovieResponse> list(Pageable pageable) {
        Page<MovieResponse> page = movieRepository.findAll(pageable).map(movieMapper::toResponse);
        return PageResponse.from(page);
    }

    public Movie getEntity(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
    }

    public MovieDetailsResponse getDetails(Long id) {
        Movie movie = getEntity(id);
        MovieResponse response = movieMapper.toResponse(movie);
        return new MovieDetailsResponse(
                response.id(),
                response.title(),
                response.description(),
                response.duration(),
                response.genre(),
                response.posterUrl(),
                response.rating(),
                reviewService.listPublicReviewsForMovie(id)
        );
    }

    @Transactional
    public MovieResponse create(MovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.title())
                .description(request.description())
                .duration(request.duration())
                .genre(request.genre())
                .posterUrl(request.posterUrl())
                .rating(request.rating())
                .build();
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = getEntity(id);
        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDuration(request.duration());
        movie.setGenre(request.genre());
        movie.setPosterUrl(request.posterUrl());
        movie.setRating(request.rating());
        return movieMapper.toResponse(movie);
    }

    @Transactional
    public void delete(Long id) {
        movieRepository.delete(getEntity(id));
    }
}
