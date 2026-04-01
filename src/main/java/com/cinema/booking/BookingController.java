package com.cinema.booking;

import com.cinema.booking.dto.BookingBatchResponse;
import com.cinema.booking.dto.BookingResponse;
import com.cinema.booking.dto.ConfirmPaymentRequest;
import com.cinema.booking.dto.CreateBookingRequest;
import com.cinema.common.dto.PageResponse;
import com.cinema.resale.ResaleService;
import com.cinema.resale.dto.ResaleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final ResaleService resaleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public BookingBatchResponse create(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

    @PostMapping("/{id}/confirm-payment")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public List<BookingResponse> confirmPayment(@PathVariable Long id, @Valid @RequestBody ConfirmPaymentRequest request) {
        return bookingService.confirmPayment(id, request);
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public PageResponse<BookingResponse> history(Pageable pageable) {
        return bookingService.history(pageable);
    }

    @PostMapping("/{id}/resale")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public ResaleResponse resale(@PathVariable Long id) {
        bookingService.markForResale(id);
        return resaleService.createListing(id);
    }
}
