package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.response.FraudAlertResponse;

import java.util.List;

public interface FraudAlertService {

    List<FraudAlertResponse> getAllAlerts();

    List<FraudAlertResponse> getPendingAlerts();

    List<FraudAlertResponse> getMyPendingAlerts();

    FraudAlertResponse markAsReviewed(
            Long alertId);

    FraudAlertResponse approveAlert(
            Long alertId);

    FraudAlertResponse rejectAlert(
            Long alertId);
}