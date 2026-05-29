package com.bankmanagementsystem.controller;

import com.bankmanagementsystem.dto.ApiResponse;
import com.bankmanagementsystem.dto.ChangePasswordRequest;
import com.bankmanagementsystem.dto.CustomerProfileResponse;
import com.bankmanagementsystem.dto.UpdateCustomerRequest;
import com.bankmanagementsystem.security.CustomUserPrincipal;
import com.bankmanagementsystem.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public ApiResponse<CustomerProfileResponse> profile(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return new ApiResponse<>(true, "Profile fetched", customerService.getProfile(principal.getUsername()));
    }

    @PutMapping("/update")
    public ApiResponse<CustomerProfileResponse> update(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return new ApiResponse<>(true, "Profile updated",
                customerService.updateProfile(principal.getUsername(), request));
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        customerService.changePassword(principal.getUsername(), request);
        return new ApiResponse<>(true, "Password changed", null);
    }
}
