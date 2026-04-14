package com.example.amazon_clone.repository;

import com.example.amazon_clone.entity.Cart;
import com.example.amazon_clone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Cart findByUserId(Long userId);
}