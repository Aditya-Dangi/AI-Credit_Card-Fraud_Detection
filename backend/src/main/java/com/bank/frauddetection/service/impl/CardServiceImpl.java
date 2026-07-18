package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.request.CreateCardRequest;
import com.bank.frauddetection.dto.response.CardResponse;
import com.bank.frauddetection.entity.*;
import com.bank.frauddetection.exception.CardLimitExceededException;
import com.bank.frauddetection.exception.CardNotFoundException;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.service.CardService;
import com.bank.frauddetection.service.EmailService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import com.bank.frauddetection.exception.AccessDeniedException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final NotificationService notificationService;
    @Override
    public CardResponse createCard(CreateCardRequest request) {
        User user = userService.getCurrentUser();
        long cardCount = cardRepository.countByUserId(user.getId());
        if (cardCount >= 3) {
            throw new CardLimitExceededException(
                    "Maximum card limit reached");
        }
        String cardNumber = generateCardNumber();
        while (cardRepository.existsByCardNumber(cardNumber)) {
            cardNumber = generateCardNumber();
        }
        Card card = Card.builder()
                .cardNumber(cardNumber)
                .holderName(user.getUsername())
                .user(user)
                .cardType(request.getCardType())
                .cvv(generateCvv())
                .issueDate(LocalDate.now())
                .expiryDate(
                        LocalDate.now()
                                .plusYears(5)
                                .format(
                                        DateTimeFormatter.ofPattern("MM/yy")
                                )
                )
                .status(CardStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .creditLimit(request.getCreditLimit())
                .currentBalance(BigDecimal.ZERO)
                .availableCredit(request.getCreditLimit())
                .build();
        Card savedCard = cardRepository.save(card);
        notificationService.createNotification(
                user,
                "Card Created",
                "Your new credit card has been created successfully.",
                NotificationType.CARD_CREATED
        );
        emailService.sendCardCreatedEmail(user, savedCard);
        return mapToResponse(savedCard);
    }

    @Override
    public List<CardResponse> getAllCards() {
        User currentUser = userService.getCurrentUser();
        if(currentUser.getRole() != Role.ADMIN){
            throw new AccessDeniedException(
                    "Only admins can view all cards");
        }
        return cardRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CardResponse getCard(Long id) {
        Card card = cardRepository.findById(id)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));
        validateCardOwnership(card);
        return mapToResponse(card);
    }

    @Override
    public CardResponse blockCard(Long id) {

        Card card = cardRepository.findById(id)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));
        validateCardOwnership(card);
        card.setStatus(CardStatus.BLOCKED);
        Card savedCard = cardRepository.save(card);
        notificationService.createNotification(
                savedCard.getUser(),
                "Card Blocked",
                "Your credit card has been blocked.",
                NotificationType.CARD_BLOCKED
        );
        emailService.sendCardBlockedEmail(
                savedCard.getUser(),
                savedCard
        );
        return mapToResponse(savedCard);
    }

    @Override
    public CardResponse activateCard(Long id) {
        Card card = cardRepository.findById(id)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));
        validateCardOwnership(card);
        card.setStatus(CardStatus.ACTIVE);
        Card savedCard = cardRepository.save(card);
        notificationService.createNotification(
                savedCard.getUser(),
                "Card Activated",
                "Your credit card has been activated.",
                NotificationType.CARD_ACTIVATED
        );
        emailService.sendCardActivatedEmail(
                savedCard.getUser(),
                savedCard
        );
        return mapToResponse(savedCard);
    }

    private CardResponse mapToResponse(Card card) {
        return CardResponse.builder()
                .id(card.getId())
                .cardNumber(card.getCardNumber())
                .holderName(card.getHolderName())
                .expiryDate(card.getExpiryDate())
                .status(card.getStatus())
                .cardType(card.getCardType())
                .creditLimit(card.getCreditLimit())
                .currentBalance(card.getCurrentBalance())
                .availableCredit(card.getAvailableCredit())
                .build();
    }

    private String generateCardNumber() {
        return "4111" +
                String.format(
                        "%012d",
                        ThreadLocalRandom.current()
                                .nextLong(
                                        100000000000L,
                                        999999999999L
                                )
                );
    }

    private String generateCvv() {

        return String.valueOf(
                ThreadLocalRandom.current()
                        .nextInt(100, 1000)
        );
    }

    @Override
    public List<CardResponse> getMyCards(){
        User user =
                userService.getCurrentUser();
        return cardRepository
                .findByUserId(
                        user.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void validateCardOwnership(
            Card card) {

        User currentUser =
                userService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (!card.getUser()
                .getId()
                .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "This card does not belong to you");
        }
    }

}