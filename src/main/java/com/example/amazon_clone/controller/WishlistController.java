package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Wishlist;
import com.example.amazon_clone.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@CrossOrigin
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/add")
    public Wishlist addToWishlist(
            @RequestParam Long userId,
            @RequestParam Long productId
    ){
        return wishlistService.addToWishlist(userId, productId);
    }

    @GetMapping("/{userId}")
    public List<Wishlist> getWishlist(@PathVariable Long userId){
        return wishlistService.getWishlist(userId);
    }

    @DeleteMapping("/remove/{id}")
    public void removeFromWishlist(@PathVariable Long id){
        wishlistService.removeFromWishlist(id);
    }

}