package com.example.amazon_clone.entity;

public enum PaymentStatus {
    PENDING("Payment initiated"),
    PROCESSING("Payment is being processed"),
    SUCCESS("Payment successful"),
    FAILED("Payment failed"),
    REFUNDED("Payment refunded"),
    CANCELLED("Payment cancelled");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}