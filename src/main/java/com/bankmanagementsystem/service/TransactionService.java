package com.bankmanagementsystem.service;

import com.bankmanagementsystem.dto.DepositRequest;
import com.bankmanagementsystem.dto.TransactionResponse;
import com.bankmanagementsystem.dto.TransferRequest;
import com.bankmanagementsystem.dto.WithdrawRequest;
import java.util.List;

public interface TransactionService {

    TransactionResponse deposit(DepositRequest request, String actorEmail);

    TransactionResponse withdraw(WithdrawRequest request, String actorEmail);

    TransactionResponse transfer(TransferRequest request, String actorEmail);

    List<TransactionResponse> historyForAccount(String accountNumber, String actorEmail);

    List<TransactionResponse> allTransactions();

    List<TransactionResponse> miniStatement(String accountNumber, String actorEmail, int limit);
}
