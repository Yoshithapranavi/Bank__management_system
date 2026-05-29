package com.bankmanagementsystem.service.impl;

import com.bankmanagementsystem.dto.AccountResponse;
import com.bankmanagementsystem.dto.CreateAccountRequest;
import com.bankmanagementsystem.entity.Account;
import com.bankmanagementsystem.entity.AccountStatus;
import com.bankmanagementsystem.entity.Customer;
import com.bankmanagementsystem.entity.Role;
import com.bankmanagementsystem.exception.AccountNotFoundException;
import com.bankmanagementsystem.exception.CustomerNotFoundException;
import com.bankmanagementsystem.exception.UnauthorizedException;
import com.bankmanagementsystem.repository.AccountRepository;
import com.bankmanagementsystem.repository.CustomerRepository;
import com.bankmanagementsystem.service.AccountService;
import com.bankmanagementsystem.util.BankNumberGenerator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountServiceImpl(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(
                        () -> new CustomerNotFoundException("Customer not found with id: " + request.customerId()));

        Account account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setAccountType(request.accountType());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setCustomer(customer);
        account.setCreatedAt(LocalDateTime.now());
        return toResponse(accountRepository.save(account));
    }

    @Override
    public AccountResponse getAccount(String accountNumber) {
        return toResponse(findAccount(accountNumber));
    }

    @Override
    public BigDecimal getBalance(String accountNumber) {
        return findAccount(accountNumber).getBalance();
    }

    @Override
    @Transactional
    public void closeAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        account.setStatus(AccountStatus.CLOSED);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void freezeAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        account.setStatus(AccountStatus.FROZEN);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void activateAccount(String accountNumber) {
        Account account = findAccount(accountNumber);
        account.setStatus(AccountStatus.ACTIVE);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    @Override
    public List<AccountResponse> getAccountsForCustomer(String email) {
        Customer customer = customerRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + email));
        return accountRepository.findByCustomerId(customer.getId()).stream().map(this::toResponse).toList();
    }

    @Override
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Account findAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
    }

    public void assertOwnerOrAdmin(String email, Account account) {
        if (account.getCustomer() == null) {
            throw new UnauthorizedException("Account owner is missing");
        }
        Customer currentCustomer = customerRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
        if (currentCustomer.getRole() == Role.ADMIN) {
            return;
        }
        if (!account.getCustomer().getEmail().equalsIgnoreCase(currentCustomer.getEmail())) {
            throw new UnauthorizedException("You are not allowed to access this account");
        }
    }

    public void assertAccountIsActive(Account account) {
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new UnauthorizedException("Account is closed");
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new UnauthorizedException("Account is frozen");
        }
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCustomer().getFullName(),
                account.getCreatedAt());
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            accountNumber = BankNumberGenerator.accountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
