package com.bankmanagementsystem.dto;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data) {
}
