package com.example.amazon_clone.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    // Shipping information
    private String shippingAddress;
    private String shippingCity;
    private String shippingState;
    private String shippingZipCode;
    private String shippingCountry;
    private String phoneNumber;

    // Tracking information
    private String trackingNumber;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = OrderStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    // Calculate total (in case it needs recalculation)
    public BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

//    // Status transitions
//    public void confirm() {
//        if (this.status != OrderStatus.PENDING) {
//            throw new IllegalStateException("Only pending orders can be confirmed");
//        }
//        this.status = OrderStatus.CONFIRMED;
//    }
//
//    public void ship(String trackingNumber) {
//        if (this.status != OrderStatus.CONFIRMED) {
//            throw new IllegalStateException("Only confirmed orders can be shipped");
//        }
//        this.status = OrderStatus.SHIPPED;
//        this.trackingNumber = trackingNumber;
//        this.shippedAt = LocalDateTime.now();
//    }
//
//    public void deliver() {
//        if (this.status != OrderStatus.SHIPPED) {
//            throw new IllegalStateException("Only shipped orders can be delivered");
//        }
//        this.status = OrderStatus.DELIVERED;
//        this.deliveredAt = LocalDateTime.now();
//    }
//
//    public void cancel() {
//        if (this.status == OrderStatus.DELIVERED) {
//            throw new IllegalStateException("Delivered orders cannot be cancelled");
//        }
//        this.status = OrderStatus.CANCELLED;
//    }
public void confirm() {
    this.status = OrderStatus.CONFIRMED;
}

    public void ship(String trackingNumber) {
        this.status = OrderStatus.SHIPPED;
        this.trackingNumber = trackingNumber;
        this.shippedAt = LocalDateTime.now();
    }

    public void deliver() {
        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    // REMOVE the canBeModified() restrictions
    public boolean canBeModified() {
        return true; // Always allow modifications
    }
}