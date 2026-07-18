package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.response.FraudAlertResponse;
import com.bank.frauddetection.service.FraudAlertService;
import jakarta.persistence.Column;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud-alerts")
@RequiredArgsConstructor
public class FraudAlertController {

    private final FraudAlertService fraudAlertService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<FraudAlertResponse> getAllAlerts() {
        return fraudAlertService.getAllAlerts();
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<FraudAlertResponse> getPendingAlerts() {
        return fraudAlertService.getPendingAlerts();
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public FraudAlertResponse approve(
            @PathVariable Long id) {

        return fraudAlertService.approveAlert(id);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public FraudAlertResponse reject(
            @PathVariable Long id) {

        return fraudAlertService.rejectAlert(id);
    }
}