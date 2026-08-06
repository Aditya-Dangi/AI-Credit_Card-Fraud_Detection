package com.bank.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number",
            unique = true,
            nullable = false)
    private String cardNumber;

    @Column(name = "holder_name",
            nullable = false)
    private String holderName;

    @Column(name = "expiry_date",
            nullable = false)
    private String expiryDate;

    @Column(name = "cvv",
            nullable = false)
    private String cvv;

    @Column(name = "issue_date",
            nullable = false)
    private LocalDate issueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false)
    private User user;

    @OneToMany(
            mappedBy = "card",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Transaction> transactions = new ArrayList<>();

    @Column(name = "credit_limit")
    private BigDecimal creditLimit;

    @Column(name = "available_credit")
    private BigDecimal availableCredit;

    @Column(name = "current_balance")
    private BigDecimal currentBalance;

    @Column(name = "billing_cycle_day")
    private Integer billingCycleDay;

    @Column(name = "payment_due_day")
    private Integer paymentDueDay;

    @Column(name = "last_statement_date")
    private LocalDate lastStatementDate;

    @Column(name = "next_statement_date")
    private LocalDate nextStatementDate;

    @Column(name = "last_payment_date")
    private LocalDate lastPaymentDate;

    @Column(name = "next_payment_due_date")
    private LocalDate nextPaymentDueDate;

    @Column(name = "current_outstanding_balance")
    private BigDecimal currentOutstandingBalance;

    @Column(name = "minimum_amount_due")
    private BigDecimal minimumAmountDue;

    @Column(name = "interest_rate")
    private BigDecimal interestRate;

    @Column(name = "late_fee")
    private BigDecimal lateFee;

    @Enumerated(EnumType.STRING)
    private CardType cardType;
}
