package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.CreateCardRequest;
import com.bank.frauddetection.dto.response.CardStatementBillingResponse;
import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.dto.response.NextDueResponse;
import com.bank.frauddetection.dto.response.UpcomingPaymentResponse;
import com.bank.frauddetection.service.BillingService;
import com.bank.frauddetection.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;
    private final BillingService billingService;

    @PostMapping
    public CardResponse createCard(
            @RequestBody CreateCardRequest request) {

        return cardService.createCard(request);
    }

    @GetMapping
    public List<CardResponse> getAllCards() {

        return cardService.getAllCards();
    }

    @PutMapping("/{id}/block")
    public CardResponse blockCard(
            @PathVariable Long id) {

        return cardService.blockCard(id);
    }

    @PutMapping("/{id}/activate")
    public CardResponse activateCard(
            @PathVariable Long id) {

        return cardService.activateCard(id);
    }

    @GetMapping("/{id}")
    public CardResponse getCard(
            @PathVariable Long id) {

        return cardService.getCard(id);
    }

    @GetMapping("/my-cards")
    public List<CardResponse>
    getMyCards() {

        return cardService.getMyCards();
    }

    @GetMapping("/upcoming-payments")
    public List<UpcomingPaymentResponse>
    getUpcomingPayments() {

        return billingService.getUpcomingPayments();
    }

    @GetMapping("/statements")
    public List<CardStatementBillingResponse>
    getStatements() {

        return billingService.getMyStatements();
    }

    @GetMapping("/{id}/statement-history")
    public List<CardStatementBillingResponse>
    getStatementHistory(
            @PathVariable Long id) {

        return billingService.getStatementHistory(id);
    }

    @GetMapping("/{id}/next-due")
    public NextDueResponse getNextDue(
            @PathVariable Long id) {

        return billingService.getNextDue(id);
    }
}
