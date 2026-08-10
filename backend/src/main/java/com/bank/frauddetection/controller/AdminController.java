package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.dto.response.DashboardResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.dto.response.UserResponse;
import com.bank.frauddetection.security.authz.RequireAdmin;
import com.bank.frauddetection.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminDashboardService adminDashboardService;
    @GetMapping("/dashboard")
    @RequireAdmin
    public DashboardResponse getDashboard() {

        return adminDashboardService.getDashboard();
    }

    @GetMapping("/users")
    @RequireAdmin
    public List<UserResponse> getUsers() {
        return adminDashboardService.getUsers();
    }

    @GetMapping("/cards")
    @RequireAdmin
    public List<CardResponse> getCards() {
        return adminDashboardService.getCards();
    }

    @GetMapping("/transactions")
    @RequireAdmin
    public List<TransactionResponse> getTransactions() {
        return adminDashboardService.getTransactions();
    }
}