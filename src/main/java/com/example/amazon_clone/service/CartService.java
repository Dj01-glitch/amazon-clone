package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.*;
import com.example.amazon_clone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Get or create cart for user - FIXED
    @Transactional
    public Cart getOrCreateCart(Long userId) {
        // First, try to find existing cart
        Cart cart = cartRepository.findByUserId(userId);

        if (cart == null) {
            // User doesn't have a cart yet - create one
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

            // Create new cart
            cart = new Cart();
            cart.setUser(user);
            cart.setItems(new ArrayList<>());  // Initialize empty items list

            // Save to database
            cart = cartRepository.save(cart);

            System.out.println("Created new cart for user: " + userId + " with cart ID: " + cart.getId());
        }

        return cart;
    }

    // Get cart with all items (eager loaded)
    @Transactional(readOnly = true)
    public Cart getCartWithItems(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> getOrCreateCart(userId));
    }

    // Add item to cart - FIXED
    @Transactional
    public CartItem addItemToCart(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        // This will create a cart if it doesn't exist
        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // Check stock availability
        if (product.getStockQuantity() == null || product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        // Check if item already exists in cart
        CartItem existingItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        if (existingItem != null) {
            // Update quantity of existing item
            int newQuantity = existingItem.getQuantity() + quantity;
            if (product.getStockQuantity() < newQuantity) {
                throw new IllegalArgumentException("Insufficient stock for total quantity");
            }
            existingItem.setQuantity(newQuantity);
            return cartItemRepository.save(existingItem);
        } else {
            // Create new cart item
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setPrice(product.getPrice()); // Snapshot current price

            // Add to cart's items list
            if (cart.getItems() == null) {
                cart.setItems(new ArrayList<>());
            }
            cart.getItems().add(newItem);

            return cartItemRepository.save(newItem);
        }
    }

    // Update item quantity
    @Transactional
    public CartItem updateItemQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        CartItem item = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    // Remove item from cart
    @Transactional
    public void removeItemFromCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) return;

        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .ifPresent(item -> {
                    cart.getItems().remove(item);
                    cartItemRepository.delete(item);
                });
    }

    // Clear entire cart
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart != null) {
            cartItemRepository.deleteAllByCartId(cart.getId());
            if (cart.getItems() != null) {
                cart.getItems().clear();
            }
        }
    }

    // Get cart total
    @Transactional(readOnly = true)
    public BigDecimal getCartTotal(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        return cart != null ? cart.getTotal() : BigDecimal.ZERO;
    }

    // Get cart item count
    @Transactional(readOnly = true)
    public int getCartItemCount(Long userId) {
        Cart cart = cartRepository.findByUserId(userId);
        return cart != null ? cart.getTotalItemCount() : 0;
    }

    // Check if product is in cart
    @Transactional(readOnly = true)
    public boolean isProductInCart(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId);
        if (cart == null) return false;

        return cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .isPresent();
    }
}