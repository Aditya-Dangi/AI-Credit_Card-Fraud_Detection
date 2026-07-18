package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.request.LoginRequest;
import com.bank.frauddetection.dto.request.RegisterRequest;
import com.bank.frauddetection.dto.response.AuthResponse;
import com.bank.frauddetection.dto.response.MessageResponse;

public interface AuthService {

    MessageResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}