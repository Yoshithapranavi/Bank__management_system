package com.bankmanagementsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateCustomerRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @Email(message = "Invalid email") @NotBlank(message = "Email is required") String email,
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits") String phone) {
}
