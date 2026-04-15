package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Review;
import com.example.amazon_clone.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    // Add review
    @PostMapping
    public ResponseEntity<Review> addReview(@Valid @RequestBody AddReviewRequest request) {
        Review review = reviewService.addReview(
                request.getUserId(),
                request.getProductId(),
                request.getRating(),
                request.getTitle(),
                request.getComment()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    // Update review
    @PutMapping("/{userId}/{productId}")
    public ResponseEntity<Review> updateReview(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody UpdateReviewRequest request) {
        Review review = reviewService.updateReview(
                userId,
                productId,
                request.getRating(),
                request.getTitle(),
                request.getComment()
        );
        return ResponseEntity.ok(review);
    }

    // Delete review
    @DeleteMapping("/{userId}/{productId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        reviewService.deleteReview(userId, productId);
        return ResponseEntity.noContent().build();
    }

    // Get all reviews for a product
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Review>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getProductReviews(productId));
    }

    // Get paginated reviews for a product
    @GetMapping("/product/{productId}/page")
    public ResponseEntity<Page<Review>> getProductReviewsPaginated(
            @PathVariable Long productId,
            Pageable pageable) {
        return ResponseEntity.ok(reviewService.getProductReviewsPaginated(productId, pageable));
    }

    // Get user's review for a specific product
    @GetMapping("/user/{userId}/product/{productId}")
    public ResponseEntity<Review> getUserReviewForProduct(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        Review review = reviewService.getUserReviewForProduct(userId, productId);
        return review != null ? ResponseEntity.ok(review) : ResponseEntity.notFound().build();
    }

    // Get all reviews by a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getUserReviews(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getUserReviews(userId));
    }

    // Get review statistics for a product
    @GetMapping("/product/{productId}/stats")
    public ResponseEntity<ReviewService.ReviewStats> getProductReviewStats(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getProductReviewStats(productId));
    }

    // Mark review as helpful
    @PostMapping("/{reviewId}/helpful")
    public ResponseEntity<Void> markHelpful(@PathVariable Long reviewId) {
        reviewService.markHelpful(reviewId);
        return ResponseEntity.ok().build();
    }

    // Request DTOs
    @lombok.Data
    static class AddReviewRequest {
        private Long userId;
        private Long productId;
        private Integer rating;
        private String title;
        private String comment;
    }

    @lombok.Data
    static class UpdateReviewRequest {
        private Integer rating;
        private String title;
        private String comment;
    }
}