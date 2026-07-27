package com.platform.payment.domain.model;

import com.platform.payment.domain.exception.InsufficientFundsException;

import java.math.BigDecimal;

public class Account {

    private final String customerId;
    private BigDecimal balance;
    private final String currency;

    public Account(String customerId, BigDecimal balance, String currency) {
        this.customerId = customerId;
        this.balance = balance;
        this.currency = currency;
    }

    public void charge(BigDecimal amount) {
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(this.customerId, amount, this.balance);
        }
        this.balance = this.balance.subtract(amount);
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }
}
