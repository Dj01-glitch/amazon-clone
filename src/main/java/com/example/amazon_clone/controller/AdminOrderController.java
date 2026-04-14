package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Order;
import com.example.amazon_clone.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@CrossOrigin
public class AdminOrderController {

    private final OrderRepository orderRepository;

    // View all orders
    @GetMapping
    public List<Order> getAllOrders(){
        return orderRepository.findAll();
    }

    // Update order status
    @PutMapping("/status")
    public Order updateOrderStatus(@RequestParam Long orderId,
                                   @RequestParam String status){

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        order.setStatus(status);

        return orderRepository.save(order);
    }

}