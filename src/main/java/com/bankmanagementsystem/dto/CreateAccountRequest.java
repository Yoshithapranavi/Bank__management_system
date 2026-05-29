package com.bankmanagementsystem.dto;

import com.bankmanagementsystem.entity.AccountType;

public record CreateAccountRequest(
        Long customerId,
        AccountType accountType) {
}
