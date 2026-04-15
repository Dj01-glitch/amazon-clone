package com.example.amazon_clone.entity;

public enum Role {
    USER,
    ADMIN;

    // Helper method for Spring Security
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}