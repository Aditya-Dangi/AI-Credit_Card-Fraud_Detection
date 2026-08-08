package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.response.FraudAlertResponse;
import com.bank.frauddetection.security.authz.RequireAdmin;
import com.bank.frauddetection.service.FraudAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud-alerts")
@RequiredArgsConstructor
public class FraudAlertController {

    private final FraudAlertService fraudAlertService;

    @GetMapping
    @RequireAdmin
    public List<FraudAlertResponse> getAllAlerts() {
        return fraudAlertService.getAllAlerts();
    }

    @GetMapping("/pending")
    @RequireAdmin
    public List<FraudAlertResponse> getPendingAlerts() {
        return fraudAlertService.getPendingAlerts();
    }

    @GetMapping("/my-pending")
    public List<FraudAlertResponse> getMyPendingAlerts() {
        return fraudAlertService.getMyPendingAlerts();
    }

    @PutMapping("/{id}/approve")
    @RequireAdmin
    public FraudAlertResponse approve(
            @PathVariable Long id) {

        return fraudAlertService.approveAlert(id);
    }

    @PutMapping("/{id}/reject")
    @RequireAdmin
    public FraudAlertResponse reject(
            @PathVariable Long id) {

        return fraudAlertService.rejectAlert(id);
    }
}