package com.cinema.cinema;

import com.cinema.cinema.dto.CinemaResponse;
import com.cinema.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    @GetMapping
    public PageResponse<CinemaResponse> list(Pageable pageable) {
        return cinemaService.list(pageable);
    }
}
