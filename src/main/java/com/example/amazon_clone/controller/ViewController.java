package com.example.amazon_clone.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String welcomePage() {
        return "welcome";
    }

    @GetMapping("/home")
    public String homePage() {
        return "index";
    }

    @GetMapping("/cart")
    public String cartPage() {
        return "cart";
    }

    @GetMapping("/orders")
    public String ordersPage() {
        return "order";
    }
    @GetMapping("/checkout")
    public String checkoutPage() {
        return "checkout";
    }
    @GetMapping("/order-confirmation")
    public String orderConfirmationPage() {
        return "order-confirmation";
    }
    @GetMapping("/order-tracking")
    public String orderTrackingPage() {
        return "order-tracking";
    }
    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public String adminPage() {
        return "admin";
    }
}