package com.cinema.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "showing", "showing.movie", "showing.screen", "showing.screen.cinema", "seat"})
    Optional<Booking> findById(Long id);

    @EntityGraph(attributePaths = {"showing", "showing.movie", "showing.screen", "showing.screen.cinema", "seat"})
    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("select b.seat.id from Booking b where b.showing.id = :showingId and b.status in :statuses")
    Set<Long> findSeatIdsByShowingAndStatuses(Long showingId, Collection<BookingStatus> statuses);

    boolean existsByUserIdAndShowingMovieIdAndStatus(Long userId, Long movieId, BookingStatus status);

    List<Booking> findByShowingIdAndSeatIdInAndStatusIn(Long showingId, Collection<Long> seatIds, Collection<BookingStatus> statuses);
}
