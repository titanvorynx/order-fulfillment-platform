package com.platform.payment.domain.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String customerId) {
        super("Account for customer " + customerId + " not found");
    }
}
