package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.response.CardStatementBillingResponse;
import com.bank.frauddetection.dto.response.NextDueResponse;
import com.bank.frauddetection.dto.response.UpcomingPaymentResponse;
import com.bank.frauddetection.entity.*;
import com.bank.frauddetection.exception.AccessDeniedException;
import com.bank.frauddetection.exception.CardNotFoundException;
import com.bank.frauddetection.repository.BillingReminderLogRepository;
import com.bank.frauddetection.repository.CardRepository;
import com.bank.frauddetection.repository.CardStatementRepository;
import com.bank.frauddetection.repository.TransactionRepository;
import com.bank.frauddetection.service.BillingService;
import com.bank.frauddetection.service.EmailService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final BigDecimal SMALL_BALANCE_LIMIT =
            new BigDecimal("500.00");
    private static final BigDecimal MINIMUM_DUE_PERCENT =
            new BigDecimal("0.05");
    private static final BigDecimal MINIMUM_DUE_FLOOR =
            new BigDecimal("100.00");

    private final CardRepository cardRepository;
    private final CardStatementRepository statementRepository;
    private final BillingReminderLogRepository reminderLogRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Override
    @Transactional
    public void generateMonthlyStatements(
            LocalDate date) {

        cardRepository.findByStatus(CardStatus.ACTIVE)
                .stream()
                .filter(card -> normalizeBillingDay(card) == date.getDayOfMonth())
                .forEach(card -> generateStatementIfMissing(card, date));
    }

    @Override
    @Transactional
    public void generateDailyReminders(
            LocalDate date) {

        createRemindersForDueDate(
                date.plusDays(7),
                date,
                ReminderType.SEVEN_DAYS_BEFORE,
                "Payment due in 7 days");

        createRemindersForDueDate(
                date.plusDays(3),
                date,
                ReminderType.THREE_DAYS_BEFORE,
                "Payment due in 3 days");

        createRemindersForDueDate(
                date,
                date,
                ReminderType.DUE_TODAY,
                "Payment due today");
    }

    @Override
    @Transactional
    public void processOverdueStatements(
            LocalDate date) {

        statementRepository
                .findByStatusInAndPaymentDueDateBefore(
                        openStatuses(),
                        date)
                .forEach(statement -> {
                    boolean lateFeeApplied =
                            amount(statement.getLateFeeCharged())
                                    .compareTo(ZERO) > 0;

                    if (!lateFeeApplied) {
                        BigDecimal lateFee =
                                amount(statement.getCard().getLateFee());

                        statement.setLateFeeCharged(lateFee);
                        statement.setOutstandingBalance(
                                amount(statement.getOutstandingBalance())
                                        .add(lateFee));

                        Card card = statement.getCard();
                        BigDecimal balance =
                                amount(card.getCurrentOutstandingBalance())
                                        .add(lateFee);
                        card.setCurrentOutstandingBalance(balance);
                        card.setCurrentBalance(balance);
                        card.setAvailableCredit(
                                amount(card.getCreditLimit())
                                        .subtract(balance));
                    }

                    statement.setStatus(CardStatementStatus.OVERDUE);
                    statementRepository.save(statement);
                    cardRepository.save(statement.getCard());

                    if (!reminderLogRepository
                            .existsByStatementIdAndReminderType(
                                    statement.getId(),
                                    ReminderType.OVERDUE)) {

                        createReminder(
                                statement,
                                ReminderType.OVERDUE,
                                date,
                                "Payment overdue");
                    }
                });
    }

    @Override
    @Transactional
    public CardStatement applyPayment(
            Card card,
            BigDecimal amount) {

        CardStatement statement =
                statementRepository
                        .findFirstByCardIdAndStatusInOrderByStatementDateDesc(
                                card.getId(),
                                openStatuses())
                        .orElse(null);

        card.setLastPaymentDate(LocalDate.now());

        if (statement == null) {
            return null;
        }

        BigDecimal paymentAmount = amount(amount);
        BigDecimal remainingOutstanding =
                amount(statement.getOutstandingBalance())
                        .subtract(paymentAmount)
                        .max(ZERO);

        BigDecimal remainingMinimum =
                amount(statement.getMinimumDue())
                        .subtract(paymentAmount)
                        .max(ZERO);

        statement.setOutstandingBalance(remainingOutstanding);
        statement.setMinimumDue(remainingMinimum);

        if (remainingOutstanding.compareTo(ZERO) == 0) {
            statement.setStatus(CardStatementStatus.PAID);
            card.setMinimumAmountDue(ZERO);
        } else if (remainingMinimum.compareTo(ZERO) == 0) {
            statement.setStatus(CardStatementStatus.PARTIALLY_PAID);
            card.setMinimumAmountDue(ZERO);
        } else {
            statement.setStatus(CardStatementStatus.PARTIALLY_PAID);
            card.setMinimumAmountDue(remainingMinimum);
        }

        card.setNextPaymentDueDate(statement.getPaymentDueDate());
        cardRepository.save(card);
        return statementRepository.save(statement);
    }

    @Override
    public List<UpcomingPaymentResponse> getUpcomingPayments() {
        User user = userService.getCurrentUser();

        return statementRepository
                .findByCardUserIdOrderByStatementDateDesc(user.getId())
                .stream()
                .filter(statement -> openStatuses()
                        .contains(statement.getStatus()))
                .sorted(Comparator.comparing(
                        CardStatement::getPaymentDueDate))
                .map(this::mapToUpcomingPayment)
                .toList();
    }

    @Override
    public List<CardStatementBillingResponse> getMyStatements() {
        User user = userService.getCurrentUser();

        return statementRepository
                .findByCardUserIdOrderByStatementDateDesc(user.getId())
                .stream()
                .map(this::mapToStatementResponse)
                .toList();
    }

    @Override
    public List<CardStatementBillingResponse> getStatementHistory(
            Long cardId) {

        Card card = getAuthorizedCard(cardId);

        return statementRepository
                .findByCardIdOrderByStatementDateDesc(card.getId())
                .stream()
                .map(this::mapToStatementResponse)
                .toList();
    }

    @Override
    public NextDueResponse getNextDue(
            Long cardId) {

        Card card = getAuthorizedCard(cardId);
        CardStatement statement =
                statementRepository
                        .findFirstByCardIdAndStatusInOrderByStatementDateDesc(
                                card.getId(),
                                openStatuses())
                        .orElse(null);

        if (statement == null) {
            return NextDueResponse.builder()
                    .cardId(card.getId())
                    .paymentDueDate(card.getNextPaymentDueDate())
                    .outstandingBalance(
                            amount(card.getCurrentOutstandingBalance()))
                    .minimumDue(amount(card.getMinimumAmountDue()))
                    .recommendedPayment(
                            recommendedPayment(
                                    amount(card.getCurrentOutstandingBalance()),
                                    amount(card.getMinimumAmountDue()),
                                    false))
                    .recommendation(
                            recommendation(
                                    amount(card.getCurrentOutstandingBalance()),
                                    false))
                    .daysRemaining(daysRemaining(
                            card.getNextPaymentDueDate()))
                    .build();
        }

        return NextDueResponse.builder()
                .cardId(card.getId())
                .statementId(statement.getId())
                .statementDate(statement.getStatementDate())
                .paymentDueDate(statement.getPaymentDueDate())
                .outstandingBalance(
                        amount(statement.getOutstandingBalance()))
                .minimumDue(amount(statement.getMinimumDue()))
                .recommendedPayment(
                        recommendedPayment(
                                amount(statement.getOutstandingBalance()),
                                amount(statement.getMinimumDue()),
                                statement.getPaymentDueDate()
                                        .isBefore(LocalDate.now())))
                .recommendation(getRecommendation(statement))
                .daysRemaining(daysRemaining(
                        statement.getPaymentDueDate()))
                .build();
    }

    @Override
    public String getRecommendation(
            CardStatement statement) {

        return recommendation(
                amount(statement.getOutstandingBalance()),
                statement.getPaymentDueDate()
                        .isBefore(LocalDate.now())
                        || statement.getStatus()
                        == CardStatementStatus.OVERDUE);
    }

    private void generateStatementIfMissing(
            Card card,
            LocalDate statementDate) {

        if (statementRepository.existsByCardIdAndStatementDate(
                card.getId(),
                statementDate)) {
            return;
        }

        LocalDate statementStartDate =
                card.getLastStatementDate() == null
                        ? previousBillingDate(card, statementDate)
                        .plusDays(1)
                        : card.getLastStatementDate()
                        .plusDays(1);

        LocalDateTime start =
                statementStartDate.atStartOfDay();
        LocalDateTime end =
                statementDate.atTime(23, 59, 59);

        BigDecimal totalSpent =
                amount(transactionRepository
                        .getSuccessfulSpendingBetween(
                                card.getId(),
                                start,
                                end));

        BigDecimal outstanding =
                amount(card.getCurrentBalance());
        BigDecimal minimumDue =
                calculateMinimumDue(outstanding);
        LocalDate paymentDueDate =
                nextDueDate(card, statementDate);

        CardStatement statement =
                CardStatement.builder()
                        .card(card)
                        .statementStartDate(statementStartDate)
                        .statementEndDate(statementDate)
                        .statementDate(statementDate)
                        .paymentDueDate(paymentDueDate)
                        .totalSpent(totalSpent)
                        .minimumDue(minimumDue)
                        .outstandingBalance(outstanding)
                        .interestCharged(ZERO)
                        .lateFeeCharged(ZERO)
                        .status(outstanding.compareTo(ZERO) == 0
                                ? CardStatementStatus.PAID
                                : CardStatementStatus.UNPAID)
                        .build();

        statementRepository.save(statement);

        card.setLastStatementDate(statementDate);
        card.setNextStatementDate(
                nextMonthlyDate(
                        statementDate.plusMonths(1),
                        normalizeBillingDay(card)));
        card.setNextPaymentDueDate(paymentDueDate);
        card.setCurrentOutstandingBalance(outstanding);
        card.setMinimumAmountDue(minimumDue);
        card.setAvailableCredit(
                amount(card.getCreditLimit())
                        .subtract(outstanding));

        cardRepository.save(card);
    }

    private void createRemindersForDueDate(
            LocalDate dueDate,
            LocalDate sentOn,
            ReminderType reminderType,
            String title) {

        statementRepository
                .findByStatusInAndPaymentDueDate(
                        openStatuses(),
                        dueDate)
                .forEach(statement -> {
                    if (!reminderLogRepository
                            .existsByStatementIdAndReminderType(
                                    statement.getId(),
                                    reminderType)) {
                        createReminder(
                                statement,
                                reminderType,
                                sentOn,
                                title);
                    }
                });
    }

    private void createReminder(
            CardStatement statement,
            ReminderType reminderType,
            LocalDate sentOn,
            String title) {

        String recommendation = getRecommendation(statement);
        Integer daysRemaining =
                daysRemaining(statement.getPaymentDueDate());

        notificationService.createPaymentReminderNotification(
                statement.getCard().getUser(),
                title,
                reminderMessage(statement, recommendation),
                recommendation,
                daysRemaining,
                statement.getPaymentDueDate(),
                statement.getOutstandingBalance());

        emailService.sendPaymentReminderEmail(
                statement.getCard().getUser(),
                statement,
                recommendation);

        reminderLogRepository.save(
                BillingReminderLog.builder()
                        .statement(statement)
                        .reminderType(reminderType)
                        .sentOn(sentOn)
                        .build());
    }

    private String reminderMessage(
            CardStatement statement,
            String recommendation) {

        return "Card ending ****"
                + lastFour(statement.getCard())
                + " has ₹"
                + amount(statement.getOutstandingBalance())
                + " outstanding. Minimum due is ₹"
                + amount(statement.getMinimumDue())
                + ". Recommendation: "
                + recommendation
                + ".";
    }

    private BigDecimal calculateMinimumDue(
            BigDecimal outstanding) {

        BigDecimal normalized = amount(outstanding);
        if (normalized.compareTo(ZERO) == 0) {
            return ZERO;
        }

        BigDecimal percentage =
                normalized.multiply(MINIMUM_DUE_PERCENT)
                        .setScale(2, RoundingMode.HALF_UP);

        if (normalized.compareTo(MINIMUM_DUE_FLOOR) <= 0) {
            return normalized;
        }

        return percentage.max(MINIMUM_DUE_FLOOR);
    }

    private BigDecimal recommendedPayment(
            BigDecimal outstanding,
            BigDecimal minimumDue,
            boolean overdue) {

        if (overdue || outstanding.compareTo(SMALL_BALANCE_LIMIT) <= 0) {
            return outstanding;
        }

        return minimumDue;
    }

    private String recommendation(
            BigDecimal outstanding,
            boolean overdue) {

        if (overdue) {
            return "Immediate Payment Required";
        }

        if (outstanding.compareTo(SMALL_BALANCE_LIMIT) <= 0) {
            return "Pay Full Amount";
        }

        return "At Least Pay Minimum Due";
    }

    private List<CardStatementStatus> openStatuses() {
        return List.of(
                CardStatementStatus.UNPAID,
                CardStatementStatus.PARTIALLY_PAID,
                CardStatementStatus.OVERDUE);
    }

    private Card getAuthorizedCard(
            Long cardId) {

        Card card =
                cardRepository.findById(cardId)
                        .orElseThrow(() ->
                                new CardNotFoundException(
                                        "Card not found"));

        User currentUser = userService.getCurrentUser();
        if (!currentUser.getRole().isAdministrator()
                && !card.getUser().getId()
                .equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "This card does not belong to you");
        }

        return card;
    }

    private UpcomingPaymentResponse mapToUpcomingPayment(
            CardStatement statement) {

        return UpcomingPaymentResponse.builder()
                .cardId(statement.getCard().getId())
                .statementId(statement.getId())
                .cardNumber(statement.getCard().getCardNumber())
                .statementDate(statement.getStatementDate())
                .paymentDueDate(statement.getPaymentDueDate())
                .outstandingBalance(
                        amount(statement.getOutstandingBalance()))
                .minimumDue(amount(statement.getMinimumDue()))
                .recommendation(getRecommendation(statement))
                .daysRemaining(daysRemaining(
                        statement.getPaymentDueDate()))
                .build();
    }

    private CardStatementBillingResponse mapToStatementResponse(
            CardStatement statement) {

        return CardStatementBillingResponse.builder()
                .id(statement.getId())
                .cardId(statement.getCard().getId())
                .cardNumber(statement.getCard().getCardNumber())
                .statementStartDate(
                        statement.getStatementStartDate())
                .statementEndDate(statement.getStatementEndDate())
                .statementDate(statement.getStatementDate())
                .paymentDueDate(statement.getPaymentDueDate())
                .totalSpent(amount(statement.getTotalSpent()))
                .minimumDue(amount(statement.getMinimumDue()))
                .outstandingBalance(
                        amount(statement.getOutstandingBalance()))
                .interestCharged(
                        amount(statement.getInterestCharged()))
                .lateFeeCharged(
                        amount(statement.getLateFeeCharged()))
                .status(statement.getStatus())
                .recommendation(getRecommendation(statement))
                .daysRemaining(daysRemaining(
                        statement.getPaymentDueDate()))
                .build();
    }

    private LocalDate nextDueDate(
            Card card,
            LocalDate statementDate) {

        LocalDate candidate =
                nextMonthlyDate(
                        statementDate,
                        normalizeDueDay(card));

        if (!candidate.isAfter(statementDate)) {
            candidate =
                    nextMonthlyDate(
                            statementDate.plusMonths(1),
                            normalizeDueDay(card));
        }

        return candidate;
    }

    private LocalDate previousBillingDate(
            Card card,
            LocalDate statementDate) {

        return nextMonthlyDate(
                statementDate.minusMonths(1),
                normalizeBillingDay(card));
    }

    private LocalDate nextMonthlyDate(
            LocalDate base,
            int requestedDay) {

        int day = Math.min(
                requestedDay,
                base.lengthOfMonth());

        return LocalDate.of(
                base.getYear(),
                base.getMonth(),
                day);
    }

    private Integer daysRemaining(
            LocalDate dueDate) {

        if (dueDate == null) {
            return null;
        }

        return Math.toIntExact(
                ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        dueDate));
    }

    private int normalizeBillingDay(
            Card card) {

        return normalizeDay(card.getBillingCycleDay(), 5);
    }

    private int normalizeDueDay(
            Card card) {

        return normalizeDay(card.getPaymentDueDay(), 25);
    }

    private int normalizeDay(
            Integer day,
            int fallback) {

        if (day == null) {
            return fallback;
        }

        return Math.min(28, Math.max(1, day));
    }

    private BigDecimal amount(
            BigDecimal value) {

        return value == null
                ? ZERO
                : value.setScale(2, RoundingMode.HALF_UP);
    }

    private String lastFour(
            Card card) {

        return card.getCardNumber()
                .substring(card.getCardNumber().length() - 4);
    }
}
