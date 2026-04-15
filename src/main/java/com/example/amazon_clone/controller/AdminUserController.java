package com.example.amazon_clone.controller;

import com.example.amazon_clone.entity.Role;
import com.example.amazon_clone.entity.User;
import com.example.amazon_clone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminUserController {

    private final UserService userService;

    @PutMapping("/{userId}/promote")
    public ResponseEntity<Map<String, String>> promoteUser(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        user.setRole(Role.ADMIN);
        userService.updateUserRole(userId, Role.ADMIN);

        return ResponseEntity.ok(Map.of(
                "message", "User promoted to ADMIN successfully",
                "userId", userId.toString()
        ));
    }

    @PutMapping("/{userId}/demote")
    public ResponseEntity<Map<String, String>> demoteUser(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        user.setRole(Role.USER);
        userService.updateUserRole(userId, Role.USER);

        return ResponseEntity.ok(Map.of(
                "message", "User demoted to USER successfully",
                "userId", userId.toString()
        ));
    }
}