package com.cinema.admin;

import com.cinema.admin.dto.OccupancyStatsResponse;
import com.cinema.admin.dto.SalesStatsResponse;
import com.cinema.booking.Booking;
import com.cinema.booking.BookingRepository;
import com.cinema.booking.BookingStatus;
import com.cinema.payment.Payment;
import com.cinema.payment.PaymentMethod;
import com.cinema.payment.PaymentRepository;
import com.cinema.payment.PaymentStatus;
import com.cinema.showing.ShowingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final PaymentRepository paymentRepository;
    private final ShowingRepository showingRepository;
    private final BookingRepository bookingRepository;

    public SalesStatsResponse sales(Long cinemaId, Long movieId, LocalDate startDate, LocalDate endDate, PaymentMethod paymentMethod) {
        List<Payment> filtered = paymentRepository.findAll().stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PAID || payment.getStatus() == PaymentStatus.REFUNDED)
                .filter(payment -> cinemaId == null || payment.getBooking().getShowing().getScreen().getCinema().getId().equals(cinemaId))
                .filter(payment -> movieId == null || payment.getBooking().getShowing().getMovie().getId().equals(movieId))
                .filter(payment -> paymentMethod == null || payment.getMethod() == paymentMethod)
                .filter(payment -> startDate == null || !payment.getBooking().getCreatedAt().toLocalDate().isBefore(startDate))
                .filter(payment -> endDate == null || !payment.getBooking().getCreatedAt().toLocalDate().isAfter(endDate))
                .toList();

        BigDecimal totalRevenue = filtered.stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PAID)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long paidBookings = filtered.stream().filter(payment -> payment.getStatus() == PaymentStatus.PAID).count();
        long refundedBookings = filtered.stream().filter(payment -> payment.getStatus() == PaymentStatus.REFUNDED).count();
        return new SalesStatsResponse(filtered.size(), totalRevenue, paidBookings, refundedBookings);
    }

    public List<OccupancyStatsResponse> occupancy(Long cinemaId) {
        return showingRepository.findAll().stream()
                .filter(showing -> cinemaId == null || showing.getScreen().getCinema().getId().equals(cinemaId))
                .map(showing -> {
                    int sold = bookingRepository.findByShowingIdAndSeatIdInAndStatusIn(
                                    showing.getId(),
                                    bookingRepository.findSeatIdsByShowingAndStatuses(showing.getId(),
                                            List.of(BookingStatus.CONFIRMED, BookingStatus.RESALE, BookingStatus.RESOLD)).stream().toList(),
                                    List.of(BookingStatus.CONFIRMED, BookingStatus.RESALE, BookingStatus.RESOLD))
                            .size();
                    int total = showing.getScreen().getTotalSeats();
                    double occupancy = total == 0 ? 0.0 : (sold * 100.0) / total;
                    return new OccupancyStatsResponse(
                            showing.getId(),
                            showing.getMovie().getTitle(),
                            showing.getScreen().getCinema().getName(),
                            showing.getScreen().getName(),
                            sold,
                            total,
                            occupancy
                    );
                })
                .toList();
    }
}
