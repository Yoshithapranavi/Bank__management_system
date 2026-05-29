package com.bankmanagementsystem.controller;

import com.bankmanagementsystem.dto.AccountResponse;
import com.bankmanagementsystem.dto.ApiResponse;
import com.bankmanagementsystem.dto.CustomerProfileResponse;
import com.bankmanagementsystem.dto.TransactionResponse;
import com.bankmanagementsystem.service.AccountService;
import com.bankmanagementsystem.service.CustomerService;
import com.bankmanagementsystem.service.TransactionService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public AdminController(CustomerService customerService, AccountService accountService,
            TransactionService transactionService) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/customers")
    public ApiResponse<List<CustomerProfileResponse>> customers() {
        return new ApiResponse<>(true, "Customers fetched", customerService.getAllCustomers());
    }

    @GetMapping("/customers/search")
    public ApiResponse<List<CustomerProfileResponse>> searchCustomers(@RequestParam String query) {
        return new ApiResponse<>(true, "Customers fetched", customerService.searchCustomers(query));
    }

    @GetMapping("/accounts")
    public ApiResponse<List<AccountResponse>> accounts() {
        return new ApiResponse<>(true, "Accounts fetched", accountService.getAllAccounts());
    }

    @PostMapping("/accounts/{accountNo}/freeze")
    public ApiResponse<Void> freezeAccount(@PathVariable String accountNo) {
        accountService.freezeAccount(accountNo);
        return new ApiResponse<>(true, "Account frozen", null);
    }

    @PostMapping("/accounts/{accountNo}/activate")
    public ApiResponse<Void> activateAccount(@PathVariable String accountNo) {
        accountService.activateAccount(accountNo);
        return new ApiResponse<>(true, "Account activated", null);
    }

    @GetMapping("/transactions")
    public ApiResponse<List<TransactionResponse>> transactions() {
        return new ApiResponse<>(true, "Transactions fetched", transactionService.allTransactions());
    }
}
