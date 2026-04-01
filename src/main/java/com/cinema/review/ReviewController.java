package com.cinema.review;

import com.cinema.review.dto.CreateReviewRequest;
import com.cinema.review.dto.ReviewResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public ReviewResponse create(@Valid @RequestBody CreateReviewRequest request) {
        return reviewService.create(request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public void delete(@PathVariable Long id) {
        reviewService.delete(id);
    }
}
