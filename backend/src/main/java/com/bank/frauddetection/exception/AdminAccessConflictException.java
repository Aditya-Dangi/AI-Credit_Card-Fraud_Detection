package com.bank.frauddetection.exception;

public class AdminAccessConflictException extends RuntimeException {
    public AdminAccessConflictException(String message) {
        super(message);
    }
}
