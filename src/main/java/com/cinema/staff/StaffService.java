package com.cinema.staff;

import com.cinema.booking.BookingService;
import com.cinema.booking.QrCodeService;
import com.cinema.booking.dto.BookingResponse;
import com.cinema.cinema.CinemaService;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.util.SecurityUtils;
import com.cinema.staff.dto.AssignmentRequest;
import com.cinema.staff.dto.AssignmentResponse;
import com.cinema.staff.dto.TicketValidationRequest;
import com.cinema.staff.dto.WalkInBookingRequest;
import com.cinema.user.User;
import com.cinema.user.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffAssignmentRepository staffAssignmentRepository;
    private final UserService userService;
    private final CinemaService cinemaService;
    private final BookingService bookingService;
    private final QrCodeService qrCodeService;

    public PageResponse<AssignmentResponse> ownAssignments(Pageable pageable) {
        Page<AssignmentResponse> page = staffAssignmentRepository.findByStaffId(SecurityUtils.currentUserId(), pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public PageResponse<AssignmentResponse> allAssignments(Pageable pageable) {
        Page<AssignmentResponse> page = staffAssignmentRepository.findAll(pageable).map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional
    public AssignmentResponse assign(Long staffId, AssignmentRequest request) {
        User staff = userService.getById(staffId);
        StaffAssignment assignment = StaffAssignment.builder()
                .staff(staff)
                .cinema(cinemaService.getEntity(request.cinemaId()))
                .task(request.task())
                .shiftStart(request.shiftStart())
                .shiftEnd(request.shiftEnd())
                .build();
        return toResponse(staffAssignmentRepository.save(assignment));
    }

    @Transactional
    public BookingResponse walkInBooking(WalkInBookingRequest request) {
        return bookingService.createWalkInBooking(request.userId(), request.showingId(), request.seatId());
    }

    @Transactional
    public BookingResponse validateTicket(TicketValidationRequest request) {
        JsonNode payload = qrCodeService.decode(request.qrCodeBase64());
        Long bookingId = payload.get("bookingId").asLong();
        return bookingService.validateTicket(bookingId);
    }

    private AssignmentResponse toResponse(StaffAssignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getStaff().getId(),
                assignment.getStaff().getEmail(),
                assignment.getCinema().getId(),
                assignment.getCinema().getName(),
                assignment.getTask(),
                assignment.getShiftStart(),
                assignment.getShiftEnd()
        );
    }
}
