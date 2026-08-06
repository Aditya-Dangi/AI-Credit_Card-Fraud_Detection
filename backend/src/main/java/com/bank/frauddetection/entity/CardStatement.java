package com.bank.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "card_statements",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_card_statement_cycle",
                        columnNames = {"card_id", "statement_date"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardStatement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(name = "statement_start_date", nullable = false)
    private LocalDate statementStartDate;

    @Column(name = "statement_end_date", nullable = false)
    private LocalDate statementEndDate;

    @Column(name = "statement_date", nullable = false)
    private LocalDate statementDate;

    @Column(name = "payment_due_date", nullable = false)
    private LocalDate paymentDueDate;

    @Column(name = "total_spent", nullable = false)
    private BigDecimal totalSpent;

    @Column(name = "minimum_due", nullable = false)
    private BigDecimal minimumDue;

    @Column(name = "outstanding_balance", nullable = false)
    private BigDecimal outstandingBalance;

    @Column(name = "interest_charged", nullable = false)
    private BigDecimal interestCharged;

    @Column(name = "late_fee_charged", nullable = false)
    private BigDecimal lateFeeCharged;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatementStatus status;
}
