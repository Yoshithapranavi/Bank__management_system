package com.bankmanagementsystem.service.impl;

import com.bankmanagementsystem.dto.AuthRegisterRequest;
import com.bankmanagementsystem.dto.AuthResponse;
import com.bankmanagementsystem.dto.LoginRequest;
import com.bankmanagementsystem.entity.Customer;
import com.bankmanagementsystem.entity.Role;
import com.bankmanagementsystem.exception.DuplicateResourceException;
import com.bankmanagementsystem.repository.CustomerRepository;
import com.bankmanagementsystem.security.CustomUserPrincipal;
import com.bankmanagementsystem.security.JwtService;
import com.bankmanagementsystem.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(AuthRegisterRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }
        if (customerRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email().toLowerCase());
        customer.setPhone(request.phone());
        customer.setPassword(passwordEncoder.encode(request.password()));
        customer.setRole(Role.CUSTOMER);
        customer.setEnabled(true);
        customerRepository.save(customer);

        CustomUserPrincipal principal = new CustomUserPrincipal(customer);
        return new AuthResponse(jwtService.generateToken(principal), "Bearer", customer.getFullName(),
                customer.getEmail(), customer.getRole().name());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));

        Customer customer = customerRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid login credentials"));
        CustomUserPrincipal principal = new CustomUserPrincipal(customer);
        return new AuthResponse(jwtService.generateToken(principal), "Bearer", customer.getFullName(),
                customer.getEmail(), customer.getRole().name());
    }
}
