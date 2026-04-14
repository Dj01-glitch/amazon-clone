package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Order;
import com.example.amazon_clone.entity.User;
import com.example.amazon_clone.repository.UserRepository;
import com.example.amazon_clone.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    // Place order for the logged-in user
    @PostMapping("/place")
    public Order placeOrder(Principal principal) {
        User user = userRepository.findByEmail(principal.getName());
        return orderService.placeOrder(user.getId());
    }

    // View order history for the logged-in user
    @GetMapping("/my-orders")
    public List<Order> getUserOrders(Principal principal) {
        User user = userRepository.findByEmail(principal.getName());
        return orderService.getUserOrders(user.getId());
    }
}