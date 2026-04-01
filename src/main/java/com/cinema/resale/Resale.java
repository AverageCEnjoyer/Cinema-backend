package com.cinema.resale;

import com.cinema.booking.Booking;
import com.cinema.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "resales")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "original_booking_id", unique = true)
    private Booking originalBooking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_user_id")
    private User newUser;

    @Column(name = "refund_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResaleStatus status;

    @Column(name = "listed_at", nullable = false)
    private OffsetDateTime listedAt;

    @Column(name = "sold_at")
    private OffsetDateTime soldAt;
}
