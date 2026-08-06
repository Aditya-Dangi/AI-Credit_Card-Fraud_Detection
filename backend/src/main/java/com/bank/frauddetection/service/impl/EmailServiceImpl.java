package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.entity.*;
import com.bank.frauddetection.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl
        implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public void sendEmail(
            String to,
            String subject,
            String body) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    @Override
    public void sendCardCreatedEmail(
            User user,
            Card card) {

        String lastFour =
                card.getCardNumber()
                        .substring(
                                card.getCardNumber()
                                        .length() - 4);

        sendEmail(
                user.getEmail(),
                "Credit Card Created Successfully",
                """
                Hello %s,

                Your credit card has been created successfully.

                Card Ending: %s
                Credit Limit: ₹%s
                Status: %s

                Thank you for banking with us.
                """
                        .formatted(
                                user.getUsername(),
                                lastFour,
                                card.getCreditLimit(),
                                card.getStatus()
                        )
        );
    }

    @Override
    public void sendCardBlockedEmail(
            User user,
            Card card) {

        String lastFour =
                card.getCardNumber()
                        .substring(
                                card.getCardNumber()
                                        .length() - 4);

        sendEmail(
                user.getEmail(),
                "Credit Card Blocked",
                """
                Hello %s,

                Your card ending with %s
                has been blocked.

                If this action was not performed by you,
                please contact support immediately.
                """
                        .formatted(
                                user.getUsername(),
                                lastFour
                        )
        );
    }

    @Override
    public void sendCardActivatedEmail(
            User user,
            Card card) {

        String lastFour =
                card.getCardNumber()
                        .substring(
                                card.getCardNumber()
                                        .length() - 4);

        sendEmail(
                user.getEmail(),
                "Credit Card Activated",
                """
                Hello %s,

                Your card ending with %s
                has been activated successfully.
                """
                        .formatted(
                                user.getUsername(),
                                lastFour
                        )
        );
    }

    @Override
    public void sendPaymentSuccessEmail(
            User user,
            Payment payment,
            Card card) {

        String lastFour =
                card.getCardNumber()
                        .substring(
                                card.getCardNumber().length() - 4);

        sendEmail(
                user.getEmail(),
                "Payment Received Successfully",
                """
                Hello %s,
    
                Your payment has been received successfully.
    
                Card Ending : %s
                Amount Paid : ₹%s
    
                Thank you for banking with us.
                """
                        .formatted(
                                user.getUsername(),
                                lastFour,
                                payment.getAmount()
                        )
        );
    }

    @Override
    public void sendTransactionSuccessEmail(
            User user,
            Transaction transaction) {

        sendEmail(
                user.getEmail(),
                "Transaction Successful",
                """
                Hello %s,
    
                Your transaction was successful.
    
                Merchant : %s
                Amount : ₹%s
                Country : %s
    
                Thank you for banking with us.
                """
                        .formatted(
                                user.getUsername(),
                                transaction.getMerchantName(),
                                transaction.getAmount(),
                                transaction.getCountry()
                        )
        );
    }

    @Override
    public void sendFraudAlertEmail(
            User user,
            FraudAlert fraudAlert) {

        sendEmail(
                user.getEmail(),
                "⚠ Fraud Alert Detected",
                """
                Hello %s,
    
                A suspicious transaction has been detected.
    
                Reason :
                %s
    
                Risk Score :
                %d
    
                The transaction has been sent
                for manual review.
    
                Please wait for further updates.
                """
                        .formatted(
                                user.getUsername(),
                                fraudAlert.getFraudReason(),
                                fraudAlert.getRiskScore()
                        )
        );
    }

    @Override
    public void sendFraudApprovedEmail(
            User user,
            FraudAlert fraudAlert) {

        sendEmail(
                user.getEmail(),
                "Fraud Review Completed",
                """
                Hello %s,
    
                Your transaction has been reviewed.
    
                Decision :
                APPROVED
    
                Reason :
                %s
    
                No further action is required.
    
                Thank you.
                """
                        .formatted(
                                user.getUsername(),
                                fraudAlert.getFraudReason()
                        )
        );
    }

    @Override
    public void sendFraudRejectedEmail(
            User user,
            FraudAlert fraudAlert) {

        sendEmail(
                user.getEmail(),
                "Card Blocked Due To Fraud",
                """
                Hello %s,
    
                Your transaction has been confirmed
                as fraudulent.
    
                Reason :
                %s
    
                Your card has been blocked
                for your security.
    
                Please contact customer support.
    
                Thank you.
                """
                        .formatted(
                                user.getUsername(),
                                fraudAlert.getFraudReason()
                        )
        );
    }

    @Override
    public void sendPaymentReminderEmail(
            User user,
            CardStatement statement,
            String recommendation) {

        Card card = statement.getCard();
        String lastFour =
                card.getCardNumber()
                        .substring(
                                card.getCardNumber().length() - 4);

        sendEmail(
                user.getEmail(),
                "Credit Card Payment Reminder",
                """
                Hello %s,

                Card ending ****%s has a payment reminder.

                Statement Date: %s
                Payment Due Date: %s
                Outstanding Balance: ₹%s
                Minimum Due: ₹%s
                Recommendation: %s

                Please make payment on time to avoid late fees.
                """
                        .formatted(
                                user.getUsername(),
                                lastFour,
                                statement.getStatementDate(),
                                statement.getPaymentDueDate(),
                                statement.getOutstandingBalance(),
                                statement.getMinimumDue(),
                                recommendation
                        )
        );
    }


}
