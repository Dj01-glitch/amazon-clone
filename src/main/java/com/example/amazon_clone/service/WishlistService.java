package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.Product;
import com.example.amazon_clone.entity.User;
import com.example.amazon_clone.entity.Wishlist;
import com.example.amazon_clone.repository.ProductRepository;
import com.example.amazon_clone.repository.UserRepository;
import com.example.amazon_clone.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    // Add item to wishlist
    @Transactional
    public Wishlist addToWishlist(Long userId, Long productId) {
        // Check if already in wishlist
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Product already in wishlist");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Wishlist wishlistItem = Wishlist.builder()
                .user(user)
                .product(product)
                .build();

        return wishlistRepository.save(wishlistItem);
    }

    // Add item with notes and priority
    @Transactional
    public Wishlist addToWishlist(Long userId, Long productId, Integer priority, String notes) {
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Product already in wishlist");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Wishlist wishlistItem = Wishlist.builder()
                .user(user)
                .product(product)
                .priority(priority != null ? priority : 0)
                .notes(notes)
                .build();

        return wishlistRepository.save(wishlistItem);
    }

    // Remove item from wishlist
    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Product not found in wishlist");
        }
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    // Clear entire wishlist
    @Transactional
    public void clearWishlist(Long userId) {
        wishlistRepository.deleteAllByUserId(userId);
    }

    // Get user's wishlist with product details
    @Transactional(readOnly = true)
    public List<Wishlist> getUserWishlist(Long userId) {
        return wishlistRepository.findByUserIdWithProduct(userId);
    }

    // Get paginated wishlist
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserWishlistPaginated(Long userId, Pageable pageable) {
        return wishlistRepository.findByUserId(userId, pageable);
    }

    // Check if product is in user's wishlist
    @Transactional(readOnly = true)
    public boolean isProductInWishlist(Long userId, Long productId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }

    // Get wishlist count for user
    @Transactional(readOnly = true)
    public long getWishlistCount(Long userId) {
        return wishlistRepository.countByUserId(userId);
    }

    // Move item from wishlist to cart
    @Transactional
    public void moveToCart(Long userId, Long productId, CartService cartService) {
        // Check if in wishlist
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new RuntimeException("Product not found in wishlist");
        }

        // Add to cart (default quantity 1)
        cartService.addItemToCart(userId, productId, 1);

        // Remove from wishlist
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    // Move all wishlist items to cart
    @Transactional
    public int moveAllToCart(Long userId, CartService cartService) {
        List<Wishlist> wishlistItems = wishlistRepository.findByUserId(userId);

        int movedCount = 0;
        for (Wishlist item : wishlistItems) {
            try {
                cartService.addItemToCart(userId, item.getProduct().getId(), 1);
                movedCount++;
            } catch (Exception e) {
                // Skip items that can't be added (e.g., out of stock)
                continue;
            }
        }

        // Clear wishlist after moving
        if (movedCount > 0) {
            wishlistRepository.deleteAllByUserId(userId);
        }

        return movedCount;
    }

    // Update wishlist item notes
    @Transactional
    public Wishlist updateNotes(Long userId, Long productId, String notes) {
        Wishlist item = wishlistRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new RuntimeException("Product not found in wishlist"));

        item.setNotes(notes);
        return wishlistRepository.save(item);
    }

    // Update priority
    @Transactional
    public Wishlist updatePriority(Long userId, Long productId, Integer priority) {
        Wishlist item = wishlistRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new RuntimeException("Product not found in wishlist"));

        item.setPriority(priority);
        return wishlistRepository.save(item);
    }

    // Get wishlist items sorted by priority
    @Transactional(readOnly = true)
    public List<Wishlist> getWishlistByPriority(Long userId) {
        return wishlistRepository.findByUserId(userId).stream()
                .sorted((a, b) -> b.getPriority().compareTo(a.getPriority()))
                .toList();
    }

    // Get most wished products (for admin/recommendations)
    @Transactional(readOnly = true)
    public List<MostWishedProduct> getMostWishedProducts(int limit) {
        return wishlistRepository.findMostWishedProducts(Pageable.ofSize(limit))
                .stream()
                .map(result -> new MostWishedProduct(
                        (Long) result[0],
                        (Long) result[1]
                ))
                .toList();
    }

    // DTO
    public record MostWishedProduct(Long productId, Long wishlistCount) {}
}