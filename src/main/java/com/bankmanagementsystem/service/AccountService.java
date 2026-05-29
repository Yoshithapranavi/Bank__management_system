package com.bankmanagementsystem.service;

import com.bankmanagementsystem.dto.AccountResponse;
import com.bankmanagementsystem.dto.CreateAccountRequest;
import com.bankmanagementsystem.entity.Account;
import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);

    AccountResponse getAccount(String accountNumber);

    Account findAccount(String accountNumber);

    BigDecimal getBalance(String accountNumber);

    void closeAccount(String accountNumber);

    void freezeAccount(String accountNumber);

    void activateAccount(String accountNumber);

    void assertOwnerOrAdmin(String email, Account account);

    void assertAccountIsActive(Account account);

    List<AccountResponse> getAccountsForCustomer(String email);

    List<AccountResponse> getAllAccounts();
}
