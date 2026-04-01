package com.cinema.booking;

import com.cinema.booking.dto.BookingBatchResponse;
import com.cinema.booking.dto.BookingResponse;
import com.cinema.booking.dto.ConfirmPaymentRequest;
import com.cinema.booking.dto.CreateBookingRequest;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ConflictException;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.common.util.SecurityUtils;
import com.cinema.payment.*;
import com.cinema.payment.dto.StripeIntentResponse;
import com.cinema.showing.Seat;
import com.cinema.showing.SeatRepository;
import com.cinema.showing.Showing;
import com.cinema.showing.ShowingService;
import com.cinema.user.User;
import com.cinema.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final ShowingService showingService;
    private final UserService userService;
    private final PaymentRepository paymentRepository;
    private final StripePaymentService stripePaymentService;
    private final QrCodeService qrCodeService;

    @Transactional
    public BookingBatchResponse createBooking(CreateBookingRequest request) {
        Long userId = SecurityUtils.currentUserId();
        User user = userService.getById(userId);
        Showing showing = showingService.getEntity(request.showingId());
        List<Seat> seats = seatRepository.findAllById(request.seatIds());

        if (seats.size() != request.seatIds().size()) {
            throw new ResourceNotFoundException("One or more seats not found");
        }

        if (!bookingRepository.findByShowingIdAndSeatIdInAndStatusIn(
                showing.getId(),
                request.seatIds(),
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.RESALE)
        ).isEmpty()) {
            throw new ConflictException("One or more seats are already reserved");
        }

        BigDecimal totalAmount = showing.getPricePerSeat().multiply(BigDecimal.valueOf(seats.size()));
        StripeIntentResponse intent = stripePaymentService.createPaymentIntent(totalAmount, "usd",
                Map.of("userId", userId.toString(), "showingId", showing.getId().toString()));

        List<Booking> bookings = seats.stream()
                .map(seat -> bookingRepository.save(Booking.builder()
                        .user(user)
                        .showing(showing)
                        .seat(seat)
                        .status(BookingStatus.PENDING)
                        .validated(false)
                        .build()))
                .toList();

        bookings.forEach(booking -> paymentRepository.save(Payment.builder()
                .booking(booking)
                .amount(showing.getPricePerSeat())
                .stripePaymentIntentId(intent.paymentIntentId())
                .method(PaymentMethod.ONLINE)
                .status(PaymentStatus.PENDING)
                .build()));

        return new BookingBatchResponse(
                bookings.stream().map(Booking::getId).toList(),
                intent.paymentIntentId(),
                intent.clientSecret(),
                totalAmount
        );
    }

    @Transactional
    public List<BookingResponse> confirmPayment(Long bookingId, ConfirmPaymentRequest request) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        if (!payment.getStripePaymentIntentId().equals(request.paymentIntentId())) {
            throw new ConflictException("Payment intent does not match booking");
        }

        PaymentIntentState state = PaymentIntentState.from(stripePaymentService.retrievePaymentIntent(request.paymentIntentId()).getStatus());
        if (!state.isPaid()) {
            throw new ConflictException("Payment has not completed yet");
        }

        List<Payment> payments = paymentRepository.findByStripePaymentIntentId(request.paymentIntentId());
        return payments.stream().map(this::confirmPaymentRow).toList();
    }

    public PageResponse<BookingResponse> history(Pageable pageable) {
        Page<BookingResponse> page = bookingRepository.findByUserIdOrderByCreatedAtDesc(SecurityUtils.currentUserId(), pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public Booking getEntity(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    @Transactional
    public BookingResponse markForResale(Long id) {
        Booking booking = getEntity(id);
        if (!booking.getUser().getId().equals(SecurityUtils.currentUserId())) {
            throw new ConflictException("You can only resell your own booking");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ConflictException("Only confirmed bookings can be listed for resale");
        }
        booking.setStatus(BookingStatus.RESALE);
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse createWalkInBooking(Long userId, Long showingId, Long seatId) {
        User user = userService.getById(userId);
        Showing showing = showingService.getEntity(showingId);
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
        if (!bookingRepository.findByShowingIdAndSeatIdInAndStatusIn(showingId, List.of(seatId),
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.RESALE)).isEmpty()) {
            throw new ConflictException("Seat is not available");
        }
        Booking booking = bookingRepository.save(Booking.builder()
                .user(user)
                .showing(showing)
                .seat(seat)
                .status(BookingStatus.CONFIRMED)
                .validated(false)
                .createdAt(OffsetDateTime.now())
                .build());
        booking.setQrCodeUrl(qrCodeService.generate(booking));
        paymentRepository.save(Payment.builder()
                .booking(booking)
                .amount(showing.getPricePerSeat())
                .method(PaymentMethod.CASH)
                .status(PaymentStatus.PAID)
                .build());
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse validateTicket(Long bookingId) {
        Booking booking = getEntity(bookingId);
        if (booking.isValidated()) {
            throw new ConflictException("Ticket already validated");
        }
        booking.setValidated(true);
        booking.setValidatedAt(OffsetDateTime.now());
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse transferToUser(Booking booking, User newUser) {
        booking.setUser(newUser);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setValidated(false);
        booking.setValidatedAt(null);
        booking.setQrCodeUrl(qrCodeService.generate(booking));
        return toResponse(booking);
    }

    public BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getShowing().getId(),
                booking.getShowing().getMovie().getTitle(),
                booking.getSeat().getId(),
                booking.getSeat().getRow() + booking.getSeat().getNumber(),
                booking.getStatus(),
                booking.getShowing().getPricePerSeat(),
                booking.getQrCodeUrl(),
                booking.isValidated(),
                booking.getCreatedAt()
        );
    }

    @Transactional
    protected BookingResponse confirmPaymentRow(Payment payment) {
        Booking booking = payment.getBooking();
        booking.setStatus(BookingStatus.CONFIRMED);
        payment.setStatus(PaymentStatus.PAID);
        booking.setQrCodeUrl(qrCodeService.generate(booking));
        return toResponse(booking);
    }

    public Payment getPaymentForBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
    }

    public record PaymentIntentState(boolean paid) {
        public static PaymentIntentState from(String status) {
            return new PaymentIntentState("succeeded".equalsIgnoreCase(status));
        }

        public boolean isPaid() {
            return paid;
        }
    }
}
