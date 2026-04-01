package com.cinema.showing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShowingRepository extends JpaRepository<Showing, Long> {

    @EntityGraph(attributePaths = {"movie", "screen", "screen.cinema"})
    Page<Showing> findByScreenCinemaId(Long cinemaId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"movie", "screen", "screen.cinema"})
    Page<Showing> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"movie", "screen", "screen.cinema"})
    Optional<Showing> findById(Long id);
}
