package com.bankmanagementsystem.dto;

import com.bankmanagementsystem.entity.AccountStatus;
import com.bankmanagementsystem.entity.AccountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        String accountNumber,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        String customerName,
        LocalDateTime createdAt) {
}
