package com.example.amazon_clone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonIgnore
    private Order order;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    // Transaction details
    private String transactionId;
    private String gatewayResponse;

    // Card details (masked for security)
    private String cardLastFour;
    private String cardBrand; // VISA, MASTERCARD, etc.

    @Column(updatable = false)
    private LocalDateTime paymentTime;

    private LocalDateTime updatedAt;

    // Billing address
    private String billingAddress;
    private String billingCity;
    private String billingState;
    private String billingZipCode;

    @PrePersist
    protected void onCreate() {
        paymentTime = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = PaymentStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESS;
    }

    public boolean isRefundable() {
        return status == PaymentStatus.SUCCESS;
    }
}