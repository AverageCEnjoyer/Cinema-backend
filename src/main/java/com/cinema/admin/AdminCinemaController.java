package com.cinema.admin;

import com.cinema.cinema.CinemaService;
import com.cinema.cinema.dto.CinemaRequest;
import com.cinema.cinema.dto.CinemaResponse;
import com.cinema.common.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cinemas")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCinemaController {

    private final CinemaService cinemaService;

    @GetMapping
    public PageResponse<CinemaResponse> list(Pageable pageable) {
        return cinemaService.list(pageable);
    }

    @PostMapping
    public CinemaResponse create(@Valid @RequestBody CinemaRequest request) {
        return cinemaService.create(request);
    }

    @PutMapping("/{id}")
    public CinemaResponse update(@PathVariable Long id, @Valid @RequestBody CinemaRequest request) {
        return cinemaService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        cinemaService.delete(id);
    }
}
