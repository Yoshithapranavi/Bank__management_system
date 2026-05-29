package com.bankmanagementsystem.dto;

import com.bankmanagementsystem.entity.Role;
import java.time.LocalDateTime;

public record CustomerProfileResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role,
        LocalDateTime createdAt,
        boolean enabled) {
}
