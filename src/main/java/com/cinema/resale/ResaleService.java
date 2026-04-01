package com.cinema.resale;

import com.cinema.booking.Booking;
import com.cinema.booking.BookingService;
import com.cinema.booking.BookingStatus;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ConflictException;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.common.util.SecurityUtils;
import com.cinema.payment.*;
import com.cinema.resale.dto.BuyResaleRequest;
import com.cinema.resale.dto.ResaleResponse;
import com.cinema.user.User;
import com.cinema.user.UserService;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResaleService {

    private final ResaleRepository resaleRepository;
    private final BookingService bookingService;
    private final UserService userService;
    private final PaymentRepository paymentRepository;
    private final StripePaymentService stripePaymentService;

    @Transactional
    public ResaleResponse createListing(Long bookingId) {
        Booking booking = bookingService.getEntity(bookingId);
        if (!booking.getUser().getId().equals(SecurityUtils.currentUserId())) {
            throw new ConflictException("You can only resell your own booking");
        }
        if (booking.getStatus() != BookingStatus.RESALE) {
            throw new ConflictException("Booking must be marked as RESALE before listing");
        }
        if (resaleRepository.existsByOriginalBookingId(bookingId)) {
            throw new ConflictException("Booking is already listed for resale");
        }
        Resale resale = Resale.builder()
                .originalBooking(booking)
                .refundAmount(booking.getShowing().getPricePerSeat().multiply(BigDecimal.valueOf(0.5)))
                .status(ResaleStatus.LISTED)
                .listedAt(OffsetDateTime.now())
                .build();
        return toResponse(resaleRepository.save(resale));
    }

    public PageResponse<ResaleResponse> list(Pageable pageable) {
        Page<ResaleResponse> page = resaleRepository.findByStatus(ResaleStatus.LISTED, pageable).map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional
    public ResaleResponse buy(Long id, BuyResaleRequest request) {
        Resale resale = resaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resale listing not found"));
        if (resale.getStatus() != ResaleStatus.LISTED) {
            throw new ConflictException("Resale listing is no longer available");
        }
        Long buyerId = SecurityUtils.currentUserId();
        if (resale.getOriginalBooking().getUser().getId().equals(buyerId)) {
            throw new ConflictException("Seller cannot buy their own resale listing");
        }

        PaymentIntent buyerIntent = stripePaymentService.chargeResale(
                resale.getOriginalBooking().getShowing().getPricePerSeat(),
                "usd",
                request.paymentMethodId(),
                Map.of("resaleId", resale.getId().toString(), "buyerId", buyerId.toString())
        );
        if (!"succeeded".equalsIgnoreCase(buyerIntent.getStatus())) {
            throw new ConflictException("Resale payment did not succeed");
        }

        Payment originalPayment = paymentRepository.findByBookingId(resale.getOriginalBooking().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Original payment not found"));
        if (originalPayment.getStripePaymentIntentId() != null) {
            stripePaymentService.refundHalf(originalPayment.getStripePaymentIntentId(), resale.getRefundAmount());
            originalPayment.setStatus(PaymentStatus.REFUNDED);
        }

        User buyer = userService.getById(buyerId);
        Booking booking = resale.getOriginalBooking();
        bookingService.transferToUser(booking, buyer);

        paymentRepository.save(Payment.builder()
                .booking(booking)
                .amount(booking.getShowing().getPricePerSeat())
                .stripePaymentIntentId(buyerIntent.getId())
                .method(PaymentMethod.ONLINE)
                .status(PaymentStatus.PAID)
                .build());

        resale.setNewUser(buyer);
        resale.setStatus(ResaleStatus.SOLD);
        resale.setSoldAt(OffsetDateTime.now());
        return toResponse(resale);
    }

    private ResaleResponse toResponse(Resale resale) {
        Booking booking = resale.getOriginalBooking();
        return new ResaleResponse(
                resale.getId(),
                booking.getId(),
                booking.getShowing().getId(),
                booking.getShowing().getMovie().getTitle(),
                booking.getShowing().getScreen().getCinema().getName(),
                booking.getShowing().getScreen().getName(),
                booking.getSeat().getRow() + booking.getSeat().getNumber(),
                booking.getUser().getEmail(),
                resale.getRefundAmount(),
                resale.getStatus(),
                resale.getListedAt(),
                resale.getSoldAt()
        );
    }
}
