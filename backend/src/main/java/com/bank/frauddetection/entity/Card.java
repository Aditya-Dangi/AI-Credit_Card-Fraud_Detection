package com.bank.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.List;
import java.util.ArrayList;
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
    private List<Transaction> transactions = new ArrayList<>();

    @Column(name = "credit_limit")
    private BigDecimal creditLimit;

    @Column(name = "available_credit")
    private BigDecimal availableCredit;

    @Column(name = "current_balance")
    private BigDecimal currentBalance;

    @Enumerated(EnumType.STRING)
    private CardType cardType;
}