package com.bankmanagementsystem.controller;

import com.bankmanagementsystem.dto.AccountResponse;
import com.bankmanagementsystem.dto.ApiResponse;
import com.bankmanagementsystem.dto.CreateAccountRequest;
import com.bankmanagementsystem.entity.Role;
import com.bankmanagementsystem.security.CustomUserPrincipal;
import com.bankmanagementsystem.service.AccountService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/create")
    public ApiResponse<AccountResponse> create(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateAccountRequest request) {
        CreateAccountRequest effectiveRequest = principal.getCustomer().getRole() == Role.ADMIN
                ? request
                : new CreateAccountRequest(principal.getCustomer().getId(), request.accountType());
        return new ApiResponse<>(true, "Account created", accountService.createAccount(effectiveRequest));
    }

    @GetMapping("/{accountNo}")
    public ApiResponse<AccountResponse> getAccount(@AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String accountNo) {
        accountService.assertOwnerOrAdmin(principal.getUsername(), accountService.findAccount(accountNo));
        return new ApiResponse<>(true, "Account fetched", accountService.getAccount(accountNo));
    }

    @GetMapping("/balance/{accountNo}")
    public ApiResponse<BigDecimal> balance(@AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String accountNo) {
        accountService.assertOwnerOrAdmin(principal.getUsername(), accountService.findAccount(accountNo));
        return new ApiResponse<>(true, "Balance fetched", accountService.getBalance(accountNo));
    }

    @PostMapping("/close/{accountNo}")
    public ApiResponse<Void> close(@AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable String accountNo) {
        accountService.assertOwnerOrAdmin(principal.getUsername(), accountService.findAccount(accountNo));
        accountService.closeAccount(accountNo);
        return new ApiResponse<>(true, "Account closed", null);
    }

    @GetMapping("/my-accounts")
    public ApiResponse<List<AccountResponse>> myAccounts(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return new ApiResponse<>(true, "Accounts fetched",
                accountService.getAccountsForCustomer(principal.getUsername()));
    }
}
