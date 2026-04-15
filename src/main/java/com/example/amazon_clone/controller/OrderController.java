package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Order;
import com.example.amazon_clone.entity.OrderStatus;
import com.example.amazon_clone.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    // Place a new order
    @PostMapping("/{userId}")
    public ResponseEntity<Order> placeOrder(
            @PathVariable Long userId,
            @RequestBody OrderService.ShippingDetails shippingDetails) {
        Order order = orderService.placeOrder(userId, shippingDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // Get user's orders
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    // Get paginated user orders
    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<Order>> getUserOrdersPaginated(
            @PathVariable Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(orderService.getUserOrdersPaginated(userId, pageable));
    }

    // Get single order by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // Cancel order
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        orderService.cancelOrder(orderId, userId);
        return ResponseEntity.ok().build();
    }

    // Update order status (Admin only)
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateStatusRequest request) {
        Order order = orderService.updateOrderStatus(orderId, request.getStatus());
        return ResponseEntity.ok(order);
    }

    // Add tracking number (Admin only)
    @PutMapping("/{orderId}/tracking")
    public ResponseEntity<Order> addTrackingNumber(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> request) {
        Order order = orderService.addTrackingNumber(orderId, request.get("trackingNumber"));
        return ResponseEntity.ok(order);
    }

    // Get orders by status (Admin only)
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }


    @lombok.Data
    static class UpdateStatusRequest {
        private OrderStatus status;
    }
}