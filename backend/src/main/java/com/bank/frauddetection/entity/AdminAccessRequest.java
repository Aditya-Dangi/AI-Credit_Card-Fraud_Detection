package com.bank.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Workflow and audit trail for administrator access.
 *
 * <p>The effective role always lives on {@link User#getRole()}; this table records how
 * a user got there (or was refused), who decided, and when.
 */
@Entity
@Table(name = "admin_access_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminAccessRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AdminRequestStatus status;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "decision_note", length = 500)
    private String decisionNote;

    /**
     * True only for the one-time bootstrap request that created the first super
     * administrator. A partial unique index guarantees at most one such row ever exists.
     */
    @Column(name = "bootstrap", nullable = false)
    private boolean bootstrap;
}
