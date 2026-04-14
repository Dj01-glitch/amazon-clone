package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.*;
import com.example.amazon_clone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLOutput;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public Cart getCartByUser(Long userId) {

        System.out.println(cartRepository.getClass());
        return cartRepository.findByUserId(userId);
    }

    public Cart addToCart(Long userId, Long productId, Integer quantity) {

        User user = userRepository.findById(userId).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();

        Cart cart = cartRepository.findByUserId(userId);

        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
            cart.setItems(new ArrayList<>());
            cart = cartRepository.save(cart);
        }

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        // 🔍 Check if product already exists in cart
        for (CartItem existingItem : cart.getItems()) {
            if (existingItem.getProduct().getId().equals(productId)) {
                existingItem.setQuantity(existingItem.getQuantity() + quantity);
                return cartRepository.save(cart);
            }
        }

        // If product not found, create new cart item
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());

        cart.getItems().add(item);

        return cartRepository.save(cart);
    }
    public void removeItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }
    public Cart updateQuantity(Long userId, Long productId, int quantity) {

        Cart cart = cartRepository.findByUserId(userId);

        for (CartItem item : cart.getItems()) {

            if (item.getProduct().getId().equals(productId)) {

                item.setQuantity(quantity);

            }

        }

        cartRepository.save(cart);

        return cart;
    }
}