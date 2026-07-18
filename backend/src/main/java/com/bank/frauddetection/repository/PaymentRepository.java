package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByCardUserId(Long userId);
    List<Payment> findByCardId(Long cardId);
}
