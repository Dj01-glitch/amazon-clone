package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Payment;
import com.example.amazon_clone.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{orderId}")
    public Payment pay(@PathVariable Long orderId,
                       @RequestParam String method) {
        return paymentService.makePayment(orderId, method);
    }
}