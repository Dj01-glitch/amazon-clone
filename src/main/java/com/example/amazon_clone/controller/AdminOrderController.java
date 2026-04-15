package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Order;
import com.example.amazon_clone.entity.OrderStatus;
import com.example.amazon_clone.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")  // Secure entire controller
public class AdminOrderController {

    private final OrderService orderService;

    // Get all orders (paginated)
    @GetMapping
    public ResponseEntity<Page<Order>> getAllOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrdersPaginated(pageable));
    }

    // Get order by ID with full details
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // Get orders by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    // Get orders by date range
    @GetMapping("/date-range")
    public ResponseEntity<List<Order>> getOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(orderService.getOrdersByDateRange(start, end));
    }

    // Get orders by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    // Update order status
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateStatusRequest request) {
        Order order = orderService.updateOrderStatus(orderId, request.getStatus());
        return ResponseEntity.ok(order);
    }

    // Add tracking number
    @PutMapping("/{orderId}/tracking")
    public ResponseEntity<Order> addTrackingNumber(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> request) {
        Order order = orderService.addTrackingNumber(orderId, request.get("trackingNumber"));
        return ResponseEntity.ok(order);
    }

    // Cancel order (admin override)
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam(required = false) String reason) {
        Order order = orderService.adminCancelOrder(orderId, reason);
        return ResponseEntity.ok(order);
    }

    // Process refund
    @PostMapping("/{orderId}/refund")
    public ResponseEntity<Map<String, String>> processRefund(
            @PathVariable Long orderId,
            @RequestBody RefundRequest request) {
        orderService.processRefund(orderId, request.getAmount(), request.getReason());
        return ResponseEntity.ok(Map.of(
                "message", "Refund processed successfully",
                "orderId", orderId.toString()
        ));
    }

    // Get order statistics
    @GetMapping("/stats")
    public ResponseEntity<OrderStats> getOrderStats() {
        return ResponseEntity.ok(orderService.getOrderStats());
    }

    // Get revenue report
    @GetMapping("/revenue")
    public ResponseEntity<RevenueReport> getRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime end) {
        return ResponseEntity.ok(orderService.getRevenueReport(start, end));
    }

    // Search orders
    @GetMapping("/search")
    public ResponseEntity<List<Order>> searchOrders(@RequestParam String query) {
        return ResponseEntity.ok(orderService.searchOrders(query));
    }

    // Bulk update order status
    @PutMapping("/bulk/status")
    public ResponseEntity<Map<String, Object>> bulkUpdateStatus(@RequestBody BulkStatusUpdateRequest request) {
        int updatedCount = orderService.bulkUpdateStatus(request.getOrderIds(), request.getStatus());
        return ResponseEntity.ok(Map.of(
                "updatedCount", updatedCount,
                "message", updatedCount + " orders updated"
        ));
    }

    // Export orders (CSV)
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDateTime end) {
        byte[] csvData = orderService.exportOrdersToCsv(start, end);
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=\"orders.csv\"")
                .body(csvData);
    }

    // Request DTOs
    @lombok.Data
    static class UpdateStatusRequest {
        private OrderStatus status;
    }

    @lombok.Data
    static class RefundRequest {
        private BigDecimal amount;
        private String reason;
    }

    @lombok.Data
    static class BulkStatusUpdateRequest {
        private List<Long> orderIds;
        private OrderStatus status;
    }

    @lombok.Data
    public static class OrderStats {
        private long totalOrders = 0;
        private long pendingOrders = 0;
        private long confirmedOrders = 0;
        private long shippedOrders = 0;
        private long deliveredOrders = 0;
        private long cancelledOrders = 0;
        private BigDecimal totalRevenue = BigDecimal.ZERO;
        private Map<String, Long> ordersByDay = new HashMap<>();
    }

    @lombok.Data
    public static class RevenueReport {
        private BigDecimal totalRevenue = BigDecimal.ZERO;
        private BigDecimal averageOrderValue = BigDecimal.ZERO;
        private long totalOrders = 0;
        private List<DailyRevenue> dailyBreakdown = new ArrayList<>();
    }

    @lombok.Data
    static class DailyRevenue {
        private LocalDateTime date;
        private BigDecimal revenue;
        private long orderCount;
    }
}