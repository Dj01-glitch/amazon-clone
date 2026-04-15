package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.*;
import com.example.amazon_clone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Review addReview(Long userId, Long productId, Integer rating, String title, String comment) {
        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        // Check if user already reviewed this product
        if (reviewRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("You have already reviewed this product");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if user actually purchased this product
        boolean hasPurchased = orderRepository.findByUserId(userId).stream()
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item -> item.getProduct().getId().equals(productId));

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(rating)
                .title(title)
                .comment(comment)
                .verifiedPurchase(hasPurchased)
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update product's average rating
        updateProductRating(productId);

        return savedReview;
    }

    @Transactional
    public Review updateReview(Long userId, Long productId, Integer rating, String title, String comment) {
        Review review = reviewRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (rating != null && rating >= 1 && rating <= 5) {
            review.setRating(rating);
        }
        if (title != null) {
            review.setTitle(title);
        }
        if (comment != null) {
            review.setComment(comment);
        }

        Review updatedReview = reviewRepository.save(review);
        updateProductRating(productId);

        return updatedReview;
    }

    @Transactional
    public void deleteReview(Long userId, Long productId) {
        if (!reviewRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Review not found");
        }
        reviewRepository.deleteByUserIdAndProductId(userId, productId);
        updateProductRating(productId);
    }

    @Transactional(readOnly = true)
    public List<Review> getProductReviews(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Transactional(readOnly = true)
    public Page<Review> getProductReviewsPaginated(Long productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable);
    }

    @Transactional(readOnly = true)
    public Review getUserReviewForProduct(Long userId, Long productId) {
        return reviewRepository.findByUserIdAndProductId(userId, productId)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Review> getUserReviews(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public ReviewStats getProductReviewStats(Long productId) {
        Double avgRating = reviewRepository.getAverageRatingByProductId(productId);
        Long totalReviews = reviewRepository.getReviewCountByProductId(productId);

        return ReviewStats.builder()
                .averageRating(avgRating != null ? avgRating : 0.0)
                .totalReviews(totalReviews != null ? totalReviews : 0L)
                .ratingDistribution(getRatingDistribution(productId))
                .build();
    }

    private void updateProductRating(Long productId) {
        Double avgRating = reviewRepository.getAverageRatingByProductId(productId);
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setRating(avgRating != null ? avgRating : 0.0);
            productRepository.save(product);
        }
    }

    private java.util.Map<Integer, Long> getRatingDistribution(Long productId) {
        java.util.Map<Integer, Long> distribution = new java.util.HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, (long) reviewRepository.findByProductIdAndRating(productId, i).size());
        }
        return distribution;
    }

    @Transactional
    public void markHelpful(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        review.incrementHelpfulCount();
        reviewRepository.save(review);
    }

    // DTO
    @lombok.Data
    @lombok.Builder
    public static class ReviewStats {
        private Double averageRating;
        private Long totalReviews;
        private java.util.Map<Integer, Long> ratingDistribution;
    }
}