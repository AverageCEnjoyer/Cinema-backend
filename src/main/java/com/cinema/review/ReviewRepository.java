package com.cinema.review;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {"user", "movie", "booking"})
    List<Review> findByMovieIdOrderByCreatedAtDesc(Long movieId);

    @Override
    @EntityGraph(attributePaths = {"user", "movie", "booking"})
    Optional<Review> findById(Long id);
}
