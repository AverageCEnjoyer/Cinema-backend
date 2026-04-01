package com.cinema.staff;

import com.cinema.booking.dto.BookingResponse;
import com.cinema.common.dto.PageResponse;
import com.cinema.staff.dto.AssignmentResponse;
import com.cinema.staff.dto.TicketValidationRequest;
import com.cinema.staff.dto.WalkInBookingRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping("/validate-ticket")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public BookingResponse validateTicket(@Valid @RequestBody TicketValidationRequest request) {
        return staffService.validateTicket(request);
    }

    @PostMapping("/walk-in-booking")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public BookingResponse walkInBooking(@Valid @RequestBody WalkInBookingRequest request) {
        return staffService.walkInBooking(request);
    }

    @GetMapping("/assignments")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public PageResponse<AssignmentResponse> assignments(Pageable pageable) {
        return staffService.ownAssignments(pageable);
    }
}
