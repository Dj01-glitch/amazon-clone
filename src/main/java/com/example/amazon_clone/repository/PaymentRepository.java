package com.example.amazon_clone.repository;

import com.example.amazon_clone.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}