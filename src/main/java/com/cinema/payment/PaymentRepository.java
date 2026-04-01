package com.cinema.payment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"booking", "booking.user", "booking.showing", "booking.showing.movie", "booking.seat"})
    Optional<Payment> findByBookingId(Long bookingId);

    @EntityGraph(attributePaths = {"booking", "booking.user", "booking.showing", "booking.showing.movie", "booking.seat"})
    List<Payment> findByStripePaymentIntentId(String stripePaymentIntentId);
}
