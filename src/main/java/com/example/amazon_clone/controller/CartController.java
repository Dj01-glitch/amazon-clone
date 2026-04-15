package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Cart;
import com.example.amazon_clone.entity.CartItem;
import com.example.amazon_clone.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    // Get user's cart
    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartWithItems(userId));
    }

    // Add item to cart
    @PostMapping("/{userId}/items")
    public ResponseEntity<CartItem> addItem(
            @PathVariable Long userId,
            @RequestBody AddItemRequest request) {
        CartItem item = cartService.addItemToCart(userId, request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(item);
    }

    // Update item quantity
    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartItem> updateItemQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody UpdateQuantityRequest request) {
        CartItem item = cartService.updateItemQuantity(userId, productId, request.getQuantity());
        return ResponseEntity.ok(item);
    }


    // Remove item from cart
    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        cartService.removeItemFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }

    // Clear cart
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    // Get cart total
    @GetMapping("/{userId}/total")
    public ResponseEntity<Map<String, BigDecimal>> getCartTotal(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("total", cartService.getCartTotal(userId)));
    }

    // Get item count
    @GetMapping("/{userId}/count")
    public ResponseEntity<Map<String, Integer>> getItemCount(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("count", cartService.getCartItemCount(userId)));
    }


    // Check if product is in cart
    @GetMapping("/{userId}/items/{productId}/exists")
    public ResponseEntity<Map<String, Boolean>> checkProductInCart(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        return ResponseEntity.ok(Map.of("exists", cartService.isProductInCart(userId, productId)));
    }



    // Request DTOs
    @lombok.Data
    static class AddItemRequest {
        private Long productId;
        private Integer quantity;
    }

    @lombok.Data
    static class UpdateQuantityRequest {
        private Integer quantity;
    }
}