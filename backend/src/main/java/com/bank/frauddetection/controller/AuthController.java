package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.LoginRequest;
import com.bank.frauddetection.dto.request.RegisterRequest;
import com.bank.frauddetection.dto.response.AuthResponse;
import com.bank.frauddetection.dto.response.MessageResponse;
import com.bank.frauddetection.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register")
    public MessageResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
    @GetMapping("/test")
    public String test() {
        return "Protected Endpoint";
    }
}