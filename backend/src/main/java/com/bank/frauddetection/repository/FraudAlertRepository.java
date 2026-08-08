package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {

    List<FraudAlert> findByReviewStatus(String reviewStatus);

    Long countByReviewStatus(String reviewStatus);

    List<FraudAlert> findByUserIdAndReviewStatus(Long userId, String reviewStatus);
}