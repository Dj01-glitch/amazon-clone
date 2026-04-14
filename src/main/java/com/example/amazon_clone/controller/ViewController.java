package com.example.amazon_clone.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    // The FIRST page users see
    @GetMapping("/")
    public String welcomePage() {
        return "welcome";
    }

    // The main shop page after logging in
    @GetMapping("/home")
    public String homePage() {
        return "index";
    }

    @GetMapping("/cart")
    public String cartPage() { return "cart"; }

    @GetMapping("/orders")
    public String ordersPage() { return "order"; }

    @GetMapping("/admin")
    public String adminPage() { return "admin"; }
}