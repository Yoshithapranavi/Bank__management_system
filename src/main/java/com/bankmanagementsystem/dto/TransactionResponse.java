package com.bankmanagementsystem.dto;

import com.bankmanagementsystem.entity.TransactionStatus;
import com.bankmanagementsystem.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        TransactionType transactionType,
        LocalDateTime transactionDate,
        TransactionStatus status,
        String description,
        String referenceNo) {
}
