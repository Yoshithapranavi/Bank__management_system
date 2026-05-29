package com.bankmanagementsystem.dto;

public record AuthResponse(
        String token,
        String tokenType,
        String fullName,
        String email,
        String role) {
}
