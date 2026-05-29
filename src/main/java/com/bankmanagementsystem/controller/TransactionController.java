package com.bankmanagementsystem.controller;

import com.bankmanagementsystem.dto.ApiResponse;
import com.bankmanagementsystem.dto.DepositRequest;
import com.bankmanagementsystem.dto.TransactionResponse;
import com.bankmanagementsystem.dto.TransferRequest;
import com.bankmanagementsystem.dto.WithdrawRequest;
import com.bankmanagementsystem.security.CustomUserPrincipal;
import com.bankmanagementsystem.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ApiResponse<TransactionResponse> deposit(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody DepositRequest request) {
        return new ApiResponse<>(true, "Deposit successful",
                transactionService.deposit(request, principal.getUsername()));
    }

    @PostMapping("/withdraw")
    public ApiResponse<TransactionResponse> withdraw(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody WithdrawRequest request) {
        return new ApiResponse<>(true, "Withdrawal successful",
                transactionService.withdraw(request, principal.getUsername()));
    }

    @PostMapping("/transfer")
    public ApiResponse<TransactionResponse> transfer(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody TransferRequest request) {
        return new ApiResponse<>(true, "Transfer successful",
                transactionService.transfer(request, principal.getUsername()));
    }

    @GetMapping("/history/{accountNo}")
    public ApiResponse<List<TransactionResponse>> history(@AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String accountNo) {
        return new ApiResponse<>(true, "Transaction history fetched",
                transactionService.historyForAccount(accountNo, principal.getUsername()));
    }

    @GetMapping("/mini-statement/{accountNo}")
    public ApiResponse<List<TransactionResponse>> miniStatement(@AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String accountNo,
            @RequestParam(defaultValue = "5") int limit) {
        return new ApiResponse<>(true, "Mini statement fetched",
                transactionService.miniStatement(accountNo, principal.getUsername(), limit));
    }
}
