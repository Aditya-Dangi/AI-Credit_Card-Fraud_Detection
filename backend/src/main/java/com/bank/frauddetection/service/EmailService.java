package com.bank.frauddetection.service;

import com.bank.frauddetection.entity.Card;
import com.bank.frauddetection.entity.CardStatement;
import com.bank.frauddetection.entity.FraudAlert;
import com.bank.frauddetection.entity.Payment;
import com.bank.frauddetection.entity.Transaction;
import com.bank.frauddetection.entity.User;

public interface EmailService {

    void sendEmail(
            String to,
            String subject,
            String body);

    void sendCardCreatedEmail(
            User user,
            Card card);

    void sendCardBlockedEmail(
            User user,
            Card card);

    void sendCardActivatedEmail(
            User user,
            Card card);

    void sendPaymentSuccessEmail(
            User user,
            Payment payment,
            Card card);

    void sendTransactionSuccessEmail(
            User user,
            Transaction transaction);

    void sendFraudAlertEmail(
            User user,
            FraudAlert fraudAlert);

    void sendFraudApprovedEmail(
            User user,
            FraudAlert fraudAlert);

    void sendFraudRejectedEmail(
            User user,
            FraudAlert fraudAlert);

    void sendPaymentReminderEmail(
            User user,
            CardStatement statement,
            String recommendation);
}
