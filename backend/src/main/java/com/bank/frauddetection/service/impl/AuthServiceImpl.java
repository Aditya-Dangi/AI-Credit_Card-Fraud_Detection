package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.request.LoginRequest;
import com.bank.frauddetection.dto.request.RegisterRequest;
import com.bank.frauddetection.dto.response.AuthResponse;
import com.bank.frauddetection.entity.Role;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.exception.EmailAlreadyExistsException;
import com.bank.frauddetection.exception.InvalidCredentialsException;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.security.JwtService;
import com.bank.frauddetection.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.bank.frauddetection.dto.response.MessageResponse;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    @Override
    public MessageResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);

        return new MessageResponse(
                "User Registered Successfully"
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(
                        request.getEmail())
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException("Invalid credentials");
        }

        String token =
                jwtService.generateToken(
                        user.getEmail(),
                        user.getRole().name());

        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getUsername(),
                user.getEmail()
        );
    }
}