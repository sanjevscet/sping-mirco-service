package com.microservices.user.controller;

import com.microservices.user.entity.User;
import com.microservices.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<Map<String, Object>>> getPendingApprovals() {
        List<User> pendingUsers = userService.getPendingAdminApprovals();
        
        List<Map<String, Object>> response = pendingUsers.stream()
                .map(user -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", user.getId());
                    userMap.put("username", user.getUsername());
                    userMap.put("email", user.getEmail());
                    userMap.put("firstName", user.getFirstName());
                    userMap.put("lastName", user.getLastName());
                    userMap.put("role", user.getRole().name());
                    userMap.put("createdAt", user.getCreatedAt());
                    return userMap;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/approve/{userId}")
    public ResponseEntity<Map<String, String>> approveAdminUser(
            @PathVariable Long userId,
            Authentication authentication) {
        
        User approver = (User) authentication.getPrincipal();
        userService.approveAdminUser(userId, approver.getId());
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Admin user approved successfully");
        return ResponseEntity.ok(response);
    }
}
