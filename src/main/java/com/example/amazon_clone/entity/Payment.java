package com.example.amazon_clone.entity;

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
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private BigDecimal amount;

    private String paymentMethod; // CARD, UPI, NETBANKING

    private String status; // SUCCESS, FAILED

    private LocalDateTime paymentTime;

    @PrePersist
    protected void onCreate() {
        paymentTime = LocalDateTime.now();
    }
}