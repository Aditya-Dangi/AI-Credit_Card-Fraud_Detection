package com.bank.frauddetection.exception;

public class CardLimitExceededException extends RuntimeException {

    public CardLimitExceededException(
            String message) {

        super(message);
    }
}
