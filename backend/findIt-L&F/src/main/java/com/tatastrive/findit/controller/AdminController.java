package com.tatastrive.findit.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tatastrive.findit.dto.AdminUserResponse;
import com.tatastrive.findit.entity.User;
import com.tatastrive.findit.service.UserService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    // Admin: Get all registered users
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        List<AdminUserResponse> users = userService.getAllRegisteredUsers()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    // Admin: Get a registered user by ID
    @GetMapping("/users/{id}")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable Long id) {

        User user = userService.getRegisteredUserById(id);

        return ResponseEntity.ok(convertToResponse(user));
    }

    // Admin: Deactivate a USER account
    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<AdminUserResponse> deactivateUser(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userService.deactivateUser(
                id, authentication.getName());

        return ResponseEntity.ok(convertToResponse(user));
    }

    // Admin: Reactivate a USER account
    @PutMapping("/users/{id}/activate")
    public ResponseEntity<AdminUserResponse> activateUser(
            @PathVariable Long id) {

        User user = userService.activateUser(id);

        return ResponseEntity.ok(convertToResponse(user));
    }

    // Convert User entity to AdminUserResponse
    private AdminUserResponse convertToResponse(User user) {

        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getMobileNumber(),
                user.isActive()
        );
    }
}
