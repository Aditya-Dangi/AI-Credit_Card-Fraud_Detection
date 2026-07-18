package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.request.PaymentRequest;
import com.bank.frauddetection.dto.response.PaymentResponse;
import com.bank.frauddetection.entity.Card;
import com.bank.frauddetection.entity.NotificationType;
import com.bank.frauddetection.entity.Payment;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.exception.AccessDeniedException;
import com.bank.frauddetection.exception.CardNotFoundException;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.PaymentRepository;
import com.bank.frauddetection.service.EmailService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.PaymentService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final CardRepository cardRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final NotificationService notificationService;
    @Override
    public PaymentResponse makePayment(PaymentRequest request) {

        Card card = cardRepository.findById(
                                request.getCardId())
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));

        User currentUser = userService.getCurrentUser();

        if (!card.getUser()
                .getId()
                .equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "This card does not belong to you");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Payment amount must be greater than zero");
        }

        if (request.getAmount().compareTo(card.getCurrentBalance()) > 0) {
            throw new RuntimeException(
                    "Payment exceeds outstanding balance");
        }

        card.setCurrentBalance(
                card.getCurrentBalance()
                        .subtract(request.getAmount()));

        card.setAvailableCredit(
                card.getCreditLimit()
                        .subtract(card.getCurrentBalance()));

        cardRepository.save(card);

        Payment payment = Payment.builder()
                                .card(card)
                                .amount(request.getAmount())
                                .paymentTime(
                                        LocalDateTime.now())
                                .build();

        Payment saved = paymentRepository.save(payment);
        notificationService.createNotification(
                currentUser,
                "Payment Successful",
                "Payment of ₹"
                        + saved.getAmount()
                        + " received successfully.",
                NotificationType.PAYMENT
        );
        System.out.println("Payment saved successfully.");
        System.out.println("Sending payment email...");
        emailService.sendPaymentSuccessEmail(
                currentUser,
                saved,
                card);
        System.out.println("Payment email method finished.");
        return PaymentResponse.builder()
                .id(saved.getId())
                .cardId(card.getId())
                .amount(saved.getAmount())
                .paymentTime(saved.getPaymentTime())
                .remainingBalance(card.getCurrentBalance())
                .availableCredit(card.getAvailableCredit())
                .build();
    }
    @Override
    public List<PaymentResponse> getMyPayments() {

        User user = userService.getCurrentUser();

        return paymentRepository
                .findByCardUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();

    }

    @Override
    public List<PaymentResponse> getCardPayments(Long cardId) {

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() ->
                        new CardNotFoundException("Card not found"));

        User currentUser = userService.getCurrentUser();

        if (!card.getUser().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "This card does not belong to you");

        }

        return paymentRepository
                .findByCardId(cardId)
                .stream()
                .map(this::mapToResponse)
                .toList();

    }

    private PaymentResponse mapToResponse(Payment payment) {

        Card card = payment.getCard();

        return PaymentResponse.builder()
                .id(payment.getId())
                .cardId(card.getId())
                .amount(payment.getAmount())
                .cardNumber(card.getCardNumber())
                .paymentTime(payment.getPaymentTime())
                .remainingBalance(card.getCurrentBalance())
                .availableCredit(card.getAvailableCredit())
                .build();

    }
}
