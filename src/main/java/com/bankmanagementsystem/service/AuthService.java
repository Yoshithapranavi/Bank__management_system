package com.bankmanagementsystem.service;

import com.bankmanagementsystem.dto.AuthResponse;
import com.bankmanagementsystem.dto.AuthRegisterRequest;
import com.bankmanagementsystem.dto.LoginRequest;

public interface AuthService {

    AuthResponse register(AuthRegisterRequest request);

    AuthResponse login(LoginRequest request);
}
