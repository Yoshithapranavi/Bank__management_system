package com.bankmanagementsystem.service.impl;

import com.bankmanagementsystem.dto.DepositRequest;
import com.bankmanagementsystem.dto.TransactionResponse;
import com.bankmanagementsystem.dto.TransferRequest;
import com.bankmanagementsystem.dto.WithdrawRequest;
import com.bankmanagementsystem.entity.Account;
import com.bankmanagementsystem.entity.Transaction;
import com.bankmanagementsystem.entity.TransactionStatus;
import com.bankmanagementsystem.entity.TransactionType;
import com.bankmanagementsystem.exception.InsufficientBalanceException;
import com.bankmanagementsystem.exception.InvalidAmountException;
import com.bankmanagementsystem.repository.AccountRepository;
import com.bankmanagementsystem.repository.TransactionRepository;
import com.bankmanagementsystem.service.TransactionService;
import com.bankmanagementsystem.util.BankNumberGenerator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountServiceImpl accountService;

    public TransactionServiceImpl(AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AccountServiceImpl accountService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    @Override
    @Transactional
    public TransactionResponse deposit(DepositRequest request, String actorEmail) {
        validateAmount(request.amount());
        Account account = accountService.findAccount(request.accountNumber());
        accountService.assertOwnerOrAdmin(actorEmail, account);
        accountService.assertAccountIsActive(account);
        account.setBalance(account.getBalance().add(request.amount()));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
        return saveTransaction(null, account.getAccountNumber(), request.amount(), TransactionType.DEPOSIT,
                request.description(), TransactionStatus.SUCCESS);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request, String actorEmail) {
        validateAmount(request.amount());
        Account account = accountService.findAccount(request.accountNumber());
        accountService.assertOwnerOrAdmin(actorEmail, account);
        accountService.assertAccountIsActive(account);
        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
        account.setBalance(account.getBalance().subtract(request.amount()));
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
        return saveTransaction(account.getAccountNumber(), null, request.amount(), TransactionType.WITHDRAWAL,
                request.description(), TransactionStatus.SUCCESS);
    }

    @Override
    @Transactional
    public TransactionResponse transfer(TransferRequest request, String actorEmail) {
        validateAmount(request.amount());
        if (request.senderAccountNumber().equals(request.receiverAccountNumber())) {
            throw new InvalidAmountException("Sender and receiver accounts must be different");
        }

        Account sender = accountService.findAccount(request.senderAccountNumber());
        Account receiver = accountService.findAccount(request.receiverAccountNumber());
        accountService.assertOwnerOrAdmin(actorEmail, sender);
        accountService.assertAccountIsActive(sender);
        accountService.assertAccountIsActive(receiver);
        if (sender.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(request.amount()));
        sender.setUpdatedAt(LocalDateTime.now());
        receiver.setBalance(receiver.getBalance().add(request.amount()));
        receiver.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(sender);
        accountRepository.save(receiver);

        return saveTransaction(sender.getAccountNumber(), receiver.getAccountNumber(), request.amount(),
                TransactionType.TRANSFER, request.description(), TransactionStatus.SUCCESS);
    }

    @Override
    public List<TransactionResponse> historyForAccount(String accountNumber, String actorEmail) {
        Account account = accountService.findAccount(accountNumber);
        accountService.assertOwnerOrAdmin(actorEmail, account);
        return transactionRepository
                .findBySenderAccountNumberOrReceiverAccountNumberOrderByTransactionDateDesc(accountNumber,
                        accountNumber)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse> allTransactions() {
        return transactionRepository.findAll().stream()
                .sorted((left, right) -> right.getTransactionDate().compareTo(left.getTransactionDate()))
                .map(this::toResponse).toList();
    }

    @Override
    public List<TransactionResponse> miniStatement(String accountNumber, String actorEmail, int limit) {
        return historyForAccount(accountNumber, actorEmail).stream().limit(Math.max(1, limit)).toList();
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }
    }

    private TransactionResponse saveTransaction(String senderAccount, String receiverAccount, BigDecimal amount,
            TransactionType type, String description, TransactionStatus status) {
        Transaction transaction = new Transaction();
        transaction.setSenderAccountNumber(senderAccount);
        transaction.setReceiverAccountNumber(receiverAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(status);
        transaction.setDescription(description);
        transaction.setReferenceNo(BankNumberGenerator.referenceNumber());
        return toResponse(transactionRepository.save(transaction));
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSenderAccountNumber(),
                transaction.getReceiverAccountNumber(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTransactionDate(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getReferenceNo());
    }
}
