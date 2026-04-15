package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Payment;
import com.example.amazon_clone.entity.PaymentStatus;
import com.example.amazon_clone.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    // Process payment (main endpoint)
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        try {
            Payment payment = paymentService.processPayment(
                    request.getOrderId(),
                    request.getAmount(),
                    request.getPaymentMethod()
            );

            return ResponseEntity.ok(PaymentResponse.fromPayment(payment));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PaymentResponse.error(e.getMessage()));
        }
    }

    // Alternative endpoint for simple order payment
    @PostMapping("/{orderId}")
    public ResponseEntity<?> payByOrderId(
            @PathVariable Long orderId,
            @RequestParam String method) {
        try {
            Payment payment = paymentService.processPaymentByOrderId(orderId, method);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    // Get payment by order ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }

    // Get payment by payment ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.getPaymentById(paymentId));
    }

    // Refund payment
    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> refundPayment(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId));
    }

    // Request DTOs
    @lombok.Data
    public static class PaymentRequest {
        private Long orderId;
        private BigDecimal amount;
        private String paymentMethod;
    }

    @lombok.Data
    @lombok.Builder
    public static class PaymentResponse {
        private Long paymentId;
        private String status;
        private String transactionId;
        private String message;
        private LocalDateTime paymentTime;
        private String paymentMethod;

        public static PaymentResponse fromPayment(Payment payment) {
            return PaymentResponse.builder()
                    .paymentId(payment.getId())
                    .status(payment.getStatus().name())
                    .transactionId(payment.getTransactionId())
                    .message(payment.getGatewayResponse())
                    .paymentTime(payment.getPaymentTime())
                    .paymentMethod(payment.getPaymentMethod().name())
                    .build();
        }

        public static PaymentResponse error(String message) {
            return PaymentResponse.builder()
                    .status("FAILED")
                    .message(message)
                    .build();
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    static class ErrorResponse {
        private String error;
    }
}