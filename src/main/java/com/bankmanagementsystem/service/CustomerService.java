package com.bankmanagementsystem.service;

import com.bankmanagementsystem.dto.ChangePasswordRequest;
import com.bankmanagementsystem.dto.CustomerProfileResponse;
import com.bankmanagementsystem.dto.UpdateCustomerRequest;
import java.util.List;

public interface CustomerService {

    CustomerProfileResponse getProfile(String email);

    CustomerProfileResponse updateProfile(String email, UpdateCustomerRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    List<CustomerProfileResponse> getAllCustomers();

    List<CustomerProfileResponse> searchCustomers(String query);
}
