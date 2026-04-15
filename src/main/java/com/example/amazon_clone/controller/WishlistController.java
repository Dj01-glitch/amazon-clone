package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Wishlist;
import com.example.amazon_clone.service.CartService;
import com.example.amazon_clone.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistService wishlistService;
    private final CartService cartService;

    // Add item to wishlist
    @PostMapping("/{userId}/items/{productId}")
    public ResponseEntity<Wishlist> addToWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        Wishlist item = wishlistService.addToWishlist(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    // Add with notes
    @PostMapping("/{userId}/items/{productId}/details")
    public ResponseEntity<Wishlist> addToWishlistWithDetails(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody AddToWishlistRequest request) {
        Wishlist item = wishlistService.addToWishlist(
                userId, productId, request.getPriority(), request.getNotes());
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    // Remove item from wishlist
    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        wishlistService.removeFromWishlist(userId, productId);
        return ResponseEntity.noContent().build();
    }

    // Clear entire wishlist
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.noContent().build();
    }

    // Get user's wishlist
    @GetMapping("/{userId}")
    public ResponseEntity<List<Wishlist>> getUserWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getUserWishlist(userId));
    }

    // Get paginated wishlist
    @GetMapping("/{userId}/page")
    public ResponseEntity<Page<Wishlist>> getUserWishlistPaginated(
            @PathVariable Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(wishlistService.getUserWishlistPaginated(userId, pageable));
    }

    // Check if product is in wishlist
    @GetMapping("/{userId}/items/{productId}/exists")
    public ResponseEntity<Map<String, Boolean>> checkProductInWishlist(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        return ResponseEntity.ok(Map.of(
                "exists", wishlistService.isProductInWishlist(userId, productId)
        ));
    }

    // Get wishlist count
    @GetMapping("/{userId}/count")
    public ResponseEntity<Map<String, Long>> getWishlistCount(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of(
                "count", wishlistService.getWishlistCount(userId)
        ));
    }

    // Move item from wishlist to cart
    @PostMapping("/{userId}/items/{productId}/move-to-cart")
    public ResponseEntity<Map<String, String>> moveToCart(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        wishlistService.moveToCart(userId, productId, cartService);
        return ResponseEntity.ok(Map.of(
                "message", "Item moved to cart successfully"
        ));
    }

    // Move all items to cart
    @PostMapping("/{userId}/move-all-to-cart")
    public ResponseEntity<Map<String, Object>> moveAllToCart(@PathVariable Long userId) {
        int movedCount = wishlistService.moveAllToCart(userId, cartService);
        return ResponseEntity.ok(Map.of(
                "movedCount", movedCount,
                "message", movedCount + " item(s) moved to cart"
        ));
    }

    // Update notes
    @PutMapping("/{userId}/items/{productId}/notes")
    public ResponseEntity<Wishlist> updateNotes(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody Map<String, String> request) {
        Wishlist item = wishlistService.updateNotes(userId, productId, request.get("notes"));
        return ResponseEntity.ok(item);
    }

    // Update priority
    @PutMapping("/{userId}/items/{productId}/priority")
    public ResponseEntity<Wishlist> updatePriority(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> request) {
        Wishlist item = wishlistService.updatePriority(userId, productId, request.get("priority"));
        return ResponseEntity.ok(item);
    }

    // Get wishlist sorted by priority
    @GetMapping("/{userId}/by-priority")
    public ResponseEntity<List<Wishlist>> getWishlistByPriority(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlistByPriority(userId));
    }

    // Get most wished products (Admin/Public)
    @GetMapping("/most-wished")
    public ResponseEntity<List<WishlistService.MostWishedProduct>> getMostWishedProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(wishlistService.getMostWishedProducts(limit));
    }

    // Request DTO
    @lombok.Data
    static class AddToWishlistRequest {
        private Integer priority;
        private String notes;
    }
}