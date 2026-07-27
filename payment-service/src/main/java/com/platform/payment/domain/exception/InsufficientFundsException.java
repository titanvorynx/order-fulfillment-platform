package com.platform.payment.domain.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String customerId, BigDecimal requested, BigDecimal available) {
        super("Insufficient funds for customer " + customerId + ": requested " + requested + ", available " + available);
    }
}
