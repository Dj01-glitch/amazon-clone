package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Cart;
import com.example.amazon_clone.entity.User;
import com.example.amazon_clone.repository.UserRepository;
import com.example.amazon_clone.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@CrossOrigin
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    // View current logged-in user's cart
    @GetMapping("/my-cart")
    public Cart getMyCart(Principal principal) {
        User user = userRepository.findByEmail(principal.getName());
        return cartService.getCartByUser(user.getId());
    }

    @PostMapping("/add")
    public Cart addToCart(Principal principal,
                          @RequestParam Long productId,
                          @RequestParam Integer quantity) {
        User user = userRepository.findByEmail(principal.getName());
        return cartService.addToCart(user.getId(), productId, quantity);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public void remove(@PathVariable Long cartItemId) {
        // removeItem should already handle the specific item ID
        cartService.removeItem(cartItemId);
    }

    @PutMapping("/update")
    public Cart updateQuantity(Principal principal,
                               @RequestParam Long productId,
                               @RequestParam int quantity) {
        User user = userRepository.findByEmail(principal.getName());
        return cartService.updateQuantity(user.getId(), productId, quantity);
    }
}