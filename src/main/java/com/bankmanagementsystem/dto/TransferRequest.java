package com.bankmanagementsystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "Sender account is required") String senderAccountNumber,
        @NotBlank(message = "Receiver account is required") String receiverAccountNumber,
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount,
        String description) {
}
