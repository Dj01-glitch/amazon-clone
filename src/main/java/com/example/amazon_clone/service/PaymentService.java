package com.example.amazon_clone.service;

import com.example.amazon_clone.entity.*;
import com.example.amazon_clone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Payment processPayment(Long orderId, BigDecimal amount, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        // Check if payment already exists for this order
        if (paymentRepository.existsByOrderId(orderId)) {
            throw new RuntimeException("Payment already exists for this order");
        }

        PaymentMethod method = parsePaymentMethod(paymentMethod);
        BigDecimal paymentAmount = amount != null ? amount : order.getTotalAmount();

        // Handle CASH ON DELIVERY separately
        if (method == PaymentMethod.CASH_ON_DELIVERY) {
            return createCashOnDeliveryPayment(order, paymentAmount);
        }

        // Handle CARD payments (Credit/Debit)
        if (method == PaymentMethod.CREDIT_CARD || method == PaymentMethod.DEBIT_CARD) {
            return processCardPayment(order, paymentAmount, method);
        }

        // Handle UPI payments
        if (method == PaymentMethod.UPI) {
            return processUpiPayment(order, paymentAmount);
        }

        // Handle NET BANKING
        if (method == PaymentMethod.NET_BANKING) {
            return processNetBankingPayment(order, paymentAmount);
        }

        // Default fallback
        return processGenericPayment(order, paymentAmount, method);
    }

    @Transactional
    public Payment processPaymentByOrderId(Long orderId, String method) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
        return processPayment(orderId, order.getTotalAmount(), method);
    }

    private Payment createCashOnDeliveryPayment(Order order, BigDecimal amount) {
        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(PaymentMethod.CASH_ON_DELIVERY)
                .status(PaymentStatus.PENDING)
                .transactionId("COD_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .gatewayResponse("Cash on Delivery - Payment will be collected at delivery")
                .paymentTime(LocalDateTime.now())
                .build();

        // Update order status
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    private Payment processCardPayment(Order order, BigDecimal amount, PaymentMethod method) {
        // Simulate card payment processing (90% success rate)
        boolean success = Math.random() < 0.9;

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(method)
                .cardBrand("VISA") // Simulated
                .cardLastFour(generateRandomLastFour())
                .paymentTime(LocalDateTime.now())
                .build();

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("CARD_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            payment.setGatewayResponse("Card payment authorized and captured");

            // Update order status
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setGatewayResponse("Card declined by issuing bank");
        }

        return paymentRepository.save(payment);
    }

    private Payment processUpiPayment(Order order, BigDecimal amount) {
        // Simulate UPI payment (95% success rate)
        boolean success = Math.random() < 0.95;

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(PaymentMethod.UPI)
                .paymentTime(LocalDateTime.now())
                .build();

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("UPI_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            payment.setGatewayResponse("UPI payment successful");

            // Update order status
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setGatewayResponse("UPI transaction failed. Please try again.");
        }

        return paymentRepository.save(payment);
    }

    private Payment processNetBankingPayment(Order order, BigDecimal amount) {
        // Simulate net banking (85% success rate)
        boolean success = Math.random() < 0.85;

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(PaymentMethod.NET_BANKING)
                .paymentTime(LocalDateTime.now())
                .build();

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("NB_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            payment.setGatewayResponse("Net banking transaction completed");

            // Update order status
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setGatewayResponse("Net banking transaction failed or timed out");
        }

        return paymentRepository.save(payment);
    }

    private Payment processGenericPayment(Order order, BigDecimal amount, PaymentMethod method) {
        boolean success = Math.random() < 0.9;

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(method)
                .paymentTime(LocalDateTime.now())
                .build();

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("TXN_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            payment.setGatewayResponse("Payment processed successfully");

            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setGatewayResponse("Payment processing failed");
        }

        return paymentRepository.save(payment);
    }

    private PaymentMethod parsePaymentMethod(String method) {
        if (method == null) return PaymentMethod.CREDIT_CARD;

        try {
            return PaymentMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Map common variations
            return switch (method.toLowerCase()) {
                case "card", "credit", "creditcard" -> PaymentMethod.CREDIT_CARD;
                case "debit", "debitcard" -> PaymentMethod.DEBIT_CARD;
                case "upi", "gpay", "phonepe", "paytm" -> PaymentMethod.UPI;
                case "netbanking", "net", "banking" -> PaymentMethod.NET_BANKING;
                case "cod", "cash", "cashondelivery" -> PaymentMethod.CASH_ON_DELIVERY;
                default -> PaymentMethod.CREDIT_CARD;
            };
        }
    }

    private String generateRandomLastFour() {
        return String.format("%04d", (int) (Math.random() * 10000));
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));
    }

    @Transactional
    public Payment refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.isRefundable()) {
            throw new RuntimeException("Payment cannot be refunded. Status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setGatewayResponse("Payment refunded");

        Order order = payment.getOrder();
        order.setStatus(OrderStatus.REFUNDED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }
}