package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Review;
import com.example.amazon_clone.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public Review addReview(
            @RequestParam Long userId,
            @RequestParam Long productId,
            @RequestParam int rating,
            @RequestParam String comment
    ){
        return reviewService.addReview(userId, productId, rating, comment);
    }

    @GetMapping("/product/{productId}")
    public List<Review> getReviews(@PathVariable Long productId){
        return reviewService.getProductReviews(productId);
    }

}