package com.bank.frauddetection.exception;

public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message){

        super(message);
    }
}
