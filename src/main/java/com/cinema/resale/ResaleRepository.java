package com.cinema.resale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResaleRepository extends JpaRepository<Resale, Long> {

    @Override
    @EntityGraph(attributePaths = {"originalBooking", "originalBooking.showing", "originalBooking.showing.movie",
            "originalBooking.showing.screen", "originalBooking.showing.screen.cinema", "originalBooking.seat",
            "originalBooking.user", "newUser"})
    Optional<Resale> findById(Long id);

    @EntityGraph(attributePaths = {"originalBooking", "originalBooking.showing", "originalBooking.showing.movie",
            "originalBooking.showing.screen", "originalBooking.showing.screen.cinema", "originalBooking.seat", "originalBooking.user"})
    Page<Resale> findByStatus(ResaleStatus status, Pageable pageable);

    boolean existsByOriginalBookingId(Long originalBookingId);
}
