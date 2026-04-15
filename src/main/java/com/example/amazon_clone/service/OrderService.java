package com.example.amazon_clone.service;

import com.example.amazon_clone.controller.AdminOrderController;
import com.example.amazon_clone.entity.*;
import com.example.amazon_clone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional
    public Order placeOrder(Long userId, ShippingDetails shippingDetails) {
        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get cart with items
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty!");
        }

        // Create a COPY of cart items to avoid Concur3t24NpUrJMNunMMASmhAM953bFGeLXzN7
        List<CartItem> cartItemsCopy = new ArrayList<>(cart.getItems());

        // Validate stock for all items
        for (CartItem cartItem : cartItemsCopy) {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() == null || product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }
        }

        // Create order
        Order order = Order.builder()
                .user(user)
                .shippingAddress(shippingDetails.getAddress())
                .shippingCity(shippingDetails.getCity())
                .shippingState(shippingDetails.getState())
                .shippingZipCode(shippingDetails.getZipCode())
                .shippingCountry(shippingDetails.getCountry())
                .phoneNumber(shippingDetails.getPhoneNumber())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        // Create order items and reduce stock
        for (CartItem cartItem : cartItemsCopy) {
            Product product = cartItem.getProduct();

            // Reduce stock
            product.reduceStock(cartItem.getQuantity());
            productRepository.save(product);

            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getPrice())
                    .build();

            order.addItem(orderItem);
            total = total.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PENDING);

        // Save order FIRST
        Order savedOrder = orderRepository.save(order);

        // NOW SAFELY CLEAR THE CART
        clearCartSafely(cart);

        return savedOrder;
    }

    /**
     * Safely clear cart items without causing StaleStateException
     */
    private void clearCartSafely(Cart cart) {
        try {
            // First, detach all items from the cart
            if (cart.getItems() != null) {
                // Clear the Java reference first
                List<CartItem> itemsToRemove = new ArrayList<>(cart.getItems());
                cart.getItems().clear();

                // Delete items one by one with error handling
                for (CartItem item : itemsToRemove) {
                    try {
                        // Use deleteById instead of delete to avoid stale state issues
                        cartItemRepository.deleteById(item.getId());
                    } catch (Exception e) {
                        // Item might already be deleted - log and continue
                        System.err.println("Could not delete cart item " + item.getId() + ": " + e.getMessage());
                    }
                }
            }

            // Save the cart (now empty)
            cartRepository.save(cart);

        } catch (Exception e) {
            // Fallback: Use native query to force delete
            System.err.println("Using fallback native query to clear cart: " + e.getMessage());
            cartItemRepository.deleteAllByCartIdNative(cart.getId());
            cart.getItems().clear();
            cartRepository.save(cart);
        }
    }

    @Transactional(readOnly = true)
    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdWithItems(userId);
    }

    @Transactional(readOnly = true)
    public Page<Order> getUserOrdersPaginated(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // REMOVE ALL RESTRICTIONS - Allow any status change
        order.setStatus(newStatus);

        // Handle stock restoration if cancelled
        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        return orderRepository.save(order);
    }
    @Transactional
    public Order addTrackingNumber(Long orderId, String trackingNumber) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setTrackingNumber(trackingNumber);
        return orderRepository.save(order);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }
    }

    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to cancel this order");
        }

        if (!order.canBeModified()) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }

        order.cancel();
        restoreStock(order);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<Order> getAllOrdersPaginated(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByDateRange(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findByCreatedAtBetween(start, end);
    }

    @Transactional
    public Order adminCancelOrder(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.cancel();
        restoreStock(order);
        return orderRepository.save(order);
    }

    @Transactional
    public void processRefund(Long orderId, BigDecimal amount, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.REFUNDED);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public AdminOrderController.OrderStats getOrderStats() {
        AdminOrderController.OrderStats stats = new AdminOrderController.OrderStats();

        List<Order> allOrders = orderRepository.findAll();

        stats.setTotalOrders(allOrders.size());
        stats.setPendingOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.PENDING).count());
        stats.setConfirmedOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.CONFIRMED).count());
        stats.setShippedOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.SHIPPED).count());
        stats.setDeliveredOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count());
        stats.setCancelledOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.CANCELLED).count());

        // Calculate total revenue from delivered orders
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.SHIPPED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.setTotalRevenue(totalRevenue);

        return stats;
    }

    @Transactional(readOnly = true)
    public AdminOrderController.RevenueReport getRevenueReport(LocalDateTime start, LocalDateTime end) {
        AdminOrderController.RevenueReport report = new AdminOrderController.RevenueReport();

        List<Order> orders = orderRepository.findByCreatedAtBetween(start, end);

        long totalOrders = orders.size();
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        report.setTotalOrders(totalOrders);
        report.setTotalRevenue(totalRevenue);
        report.setAverageOrderValue(averageOrderValue);

        return report;
    }

    @Transactional(readOnly = true)
    public List<Order> searchOrders(String query) {
        return orderRepository.searchOrders(query);
    }

    @Transactional
    public int bulkUpdateStatus(List<Long> orderIds, OrderStatus status) {
        List<Order> orders = orderRepository.findAllById(orderIds);
        orders.forEach(order -> order.setStatus(status));
        orderRepository.saveAll(orders);
        return orders.size();
    }

    public byte[] exportOrdersToCsv(LocalDateTime start, LocalDateTime end) {
        return new byte[0];
    }

    // Shipping details DTO
    @lombok.Data
    public static class ShippingDetails {
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String country;
        private String phoneNumber;
    }
}