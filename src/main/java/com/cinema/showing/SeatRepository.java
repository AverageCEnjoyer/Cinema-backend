package com.cinema.showing;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    @EntityGraph(attributePaths = {"screen"})
    List<Seat> findByScreenIdOrderByRowAscNumberAsc(Long screenId);

    long countByScreenId(Long screenId);

    void deleteByScreenId(Long screenId);
}
