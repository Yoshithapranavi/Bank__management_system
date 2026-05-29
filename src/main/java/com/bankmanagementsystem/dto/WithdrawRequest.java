package com.bankmanagementsystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record WithdrawRequest(
        @NotBlank(message = "Account number is required") String accountNumber,
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount,
        String description) {
}
