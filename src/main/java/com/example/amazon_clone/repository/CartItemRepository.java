package com.example.amazon_clone.repository;

import com.example.amazon_clone.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}