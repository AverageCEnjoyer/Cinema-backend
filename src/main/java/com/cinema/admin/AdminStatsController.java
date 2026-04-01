package com.cinema.admin;

import com.cinema.admin.dto.OccupancyStatsResponse;
import com.cinema.admin.dto.SalesStatsResponse;
import com.cinema.payment.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatsController {

    private final StatsService statsService;

    @GetMapping("/sales")
    public SalesStatsResponse sales(
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) PaymentMethod paymentMethod
    ) {
        return statsService.sales(cinemaId, movieId, startDate, endDate, paymentMethod);
    }

    @GetMapping("/occupancy")
    public List<OccupancyStatsResponse> occupancy(@RequestParam(required = false) Long cinemaId) {
        return statsService.occupancy(cinemaId);
    }
}
