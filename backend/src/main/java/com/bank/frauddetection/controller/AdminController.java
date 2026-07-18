package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.dto.response.DashboardResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.dto.response.UserResponse;
import com.bank.frauddetection.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminDashboardService adminDashboardService;
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardResponse getDashboard() {

        return adminDashboardService.getDashboard();
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsers() {
        return adminDashboardService.getUsers();
    }

    @GetMapping("/cards")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CardResponse> getCards() {
        return adminDashboardService.getCards();
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TransactionResponse> getTransactions() {
        return adminDashboardService.getTransactions();
    }
}