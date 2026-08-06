package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.Card;
import com.bank.frauddetection.entity.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByCardNumber(String cardNumber);

    boolean existsByCardNumber(String cardNumber);

    long countByUserId(Long userId);

    List<Card> findByUserId(Long userId);

    Long countByStatus(CardStatus status);

    List<Card> findByStatus(CardStatus status);
}
