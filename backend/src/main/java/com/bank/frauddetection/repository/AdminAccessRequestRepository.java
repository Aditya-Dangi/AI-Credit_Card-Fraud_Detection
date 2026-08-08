package com.bank.frauddetection.repository;

import com.bank.frauddetection.entity.AdminAccessRequest;
import com.bank.frauddetection.entity.AdminRequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdminAccessRequestRepository
        extends JpaRepository<AdminAccessRequest, Long> {

    boolean existsByBootstrapTrue();

    boolean existsByUserIdAndStatus(
            Long userId,
            AdminRequestStatus status);

    Optional<AdminAccessRequest> findFirstByUserIdOrderByRequestedAtDescIdDesc(Long userId);

    Optional<AdminAccessRequest> findFirstByUserIdAndStatusOrderByReviewedAtDescIdDesc(
            Long userId,
            AdminRequestStatus status);

    List<AdminAccessRequest> findByStatusOrderByRequestedAtDesc(AdminRequestStatus status);

    List<AdminAccessRequest> findAllByOrderByRequestedAtDesc();

    /**
     * Locks the row for the duration of the transaction so two administrators cannot
     * decide the same request concurrently.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AdminAccessRequest r where r.id = :id")
    Optional<AdminAccessRequest> findByIdForUpdate(@Param("id") Long id);
}
