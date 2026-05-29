package com.bankmanagementsystem.service.impl;

import com.bankmanagementsystem.dto.ChangePasswordRequest;
import com.bankmanagementsystem.dto.CustomerProfileResponse;
import com.bankmanagementsystem.dto.UpdateCustomerRequest;
import com.bankmanagementsystem.entity.Customer;
import com.bankmanagementsystem.exception.CustomerNotFoundException;
import com.bankmanagementsystem.exception.DuplicateResourceException;
import com.bankmanagementsystem.exception.UnauthorizedException;
import com.bankmanagementsystem.repository.CustomerRepository;
import com.bankmanagementsystem.service.CustomerService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImpl(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CustomerProfileResponse getProfile(String email) {
        return toResponse(findCustomer(email));
    }

    @Override
    @Transactional
    public CustomerProfileResponse updateProfile(String email, UpdateCustomerRequest request) {
        Customer customer = findCustomer(email);
        if (!customer.getEmail().equalsIgnoreCase(request.email())
                && customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in use");
        }
        if (!customer.getPhone().equals(request.phone()) && customerRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone number already in use");
        }

        customer.setFullName(request.fullName());
        customer.setEmail(request.email().toLowerCase());
        customer.setPhone(request.phone());
        customer.setUpdatedAt(LocalDateTime.now());
        return toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        Customer customer = findCustomer(email);
        if (!passwordEncoder.matches(request.currentPassword(), customer.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        customer.setPassword(passwordEncoder.encode(request.newPassword()));
        customer.setUpdatedAt(LocalDateTime.now());
        customerRepository.save(customer);
    }

    @Override
    public List<CustomerProfileResponse> getAllCustomers() {
        return customerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<CustomerProfileResponse> searchCustomers(String query) {
        return customerRepository
                .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(query, query,
                        query)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Customer findCustomer(String email) {
        return customerRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + email));
    }

    private CustomerProfileResponse toResponse(Customer customer) {
        return new CustomerProfileResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getRole(),
                customer.getCreatedAt(),
                customer.isEnabled());
    }
}
