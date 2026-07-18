package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.dto.response.DashboardResponse;
import com.bank.frauddetection.dto.response.TransactionResponse;
import com.bank.frauddetection.dto.response.UserResponse;

import java.util.List;

public interface AdminDashboardService {
    DashboardResponse getDashboard();
    List<UserResponse> getUsers();

    List<CardResponse> getCards();

    List<TransactionResponse> getTransactions();
}