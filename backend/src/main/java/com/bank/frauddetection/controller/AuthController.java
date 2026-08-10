package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.LoginRequest;
import com.bank.frauddetection.dto.request.RegisterRequest;
import com.bank.frauddetection.dto.response.AuthResponse;
import com.bank.frauddetection.dto.response.MessageResponse;
import com.bank.frauddetection.dto.response.UserResponse;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.service.AuthService;
import com.bank.frauddetection.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    private final UserService userService;

    @PostMapping("/register")
    public MessageResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * Current identity straight from the database, so clients can refresh a role that
     * changed after their token was issued (for example, after admin approval).
     */
    @GetMapping("/me")
    public UserResponse me() {

        User user = userService.getCurrentUser();

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @GetMapping("/test")
    public String test() {
        return "Protected Endpoint";
    }
}
