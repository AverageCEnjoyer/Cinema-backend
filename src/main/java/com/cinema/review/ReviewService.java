package com.cinema.review;

import com.cinema.booking.Booking;
import com.cinema.booking.BookingRepository;
import com.cinema.booking.BookingStatus;
import com.cinema.common.exception.ConflictException;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.common.util.SecurityUtils;
import com.cinema.movie.Movie;
import com.cinema.movie.MovieRepository;
import com.cinema.review.dto.CreateReviewRequest;
import com.cinema.review.dto.ReviewResponse;
import com.cinema.user.User;
import com.cinema.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final UserService userService;

    public List<ReviewResponse> listPublicReviewsForMovie(Long movieId) {
        return reviewRepository.findByMovieIdOrderByCreatedAtDesc(movieId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse create(CreateReviewRequest request) {
        Long userId = SecurityUtils.currentUserId();
        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new ConflictException("Booking does not belong to current user");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED || !booking.getShowing().getMovie().getId().equals(request.movieId())) {
            throw new ConflictException("User can only review movies with a confirmed booking");
        }
        if (!bookingRepository.existsByUserIdAndShowingMovieIdAndStatus(userId, request.movieId(), BookingStatus.CONFIRMED)) {
            throw new ConflictException("No confirmed booking found for this movie");
        }

        User user = userService.getById(userId);
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        Review review = Review.builder()
                .user(user)
                .movie(movie)
                .booking(booking)
                .rating(request.rating())
                .comment(request.comment())
                .build();
        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void delete(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getUser().getId().equals(SecurityUtils.currentUserId())) {
            throw new ConflictException("You can only delete your own reviews");
        }
        reviewRepository.delete(review);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getUser().getId(),
                review.getUser().getName(),
                review.getMovie().getId(),
                review.getBooking().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
