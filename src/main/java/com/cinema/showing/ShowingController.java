package com.cinema.showing;

import com.cinema.common.dto.PageResponse;
import com.cinema.showing.dto.SeatResponse;
import com.cinema.showing.dto.ShowingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ShowingController {

    private final ShowingService showingService;

    @GetMapping("/api/cinemas/{id}/showings")
    public PageResponse<ShowingResponse> showingsByCinema(@PathVariable Long id, Pageable pageable) {
        return showingService.listByCinema(id, pageable);
    }

    @GetMapping("/api/showings")
    public PageResponse<ShowingResponse> list(Pageable pageable) {
        return showingService.listAll(pageable);
    }

    @GetMapping("/api/showings/{id}/seats")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public List<SeatResponse> listSeats(@PathVariable Long id) {
        return showingService.listAvailableSeats(id);
    }
}
