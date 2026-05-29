package com.bankmanagementsystem.repository;

import com.bankmanagementsystem.entity.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findBySenderAccountNumberOrReceiverAccountNumberOrderByTransactionDateDesc(
            String senderAccountNumber, String receiverAccountNumber);

    List<Transaction> findByTransactionTypeOrderByTransactionDateDesc(
            com.bankmanagementsystem.entity.TransactionType transactionType);
}
