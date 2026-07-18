package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.PaymentRequest;
import com.bank.frauddetection.dto.response.PaymentResponse;
import com.bank.frauddetection.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    @PostMapping
    public PaymentResponse makePayment(@RequestBody PaymentRequest request) {
        return paymentService.makePayment(request);
    }

    @GetMapping
    public List<PaymentResponse> getMyPayments() {
        return paymentService.getMyPayments();
    }

    @GetMapping("/card/{cardId}")
    public List<PaymentResponse> getCardPayments(
            @PathVariable Long cardId) {
        return paymentService.getCardPayments(cardId);
    }
}