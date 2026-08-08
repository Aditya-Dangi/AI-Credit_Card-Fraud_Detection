package com.bank.frauddetection.entity;

public enum Role {
    SUPER_ADMIN,
    ADMIN,
    CUSTOMER;

    public boolean isAdministrator() {
        return this == ADMIN || this == SUPER_ADMIN;
    }
}
