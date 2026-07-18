package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.request.PaymentRequest;
import com.bank.frauddetection.dto.response.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse makePayment(PaymentRequest request);
    List<PaymentResponse> getMyPayments();

    List<PaymentResponse> getCardPayments(Long cardId);
}
