package com.platform.payment.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @Column(name = "customer_id")
    private String customerId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, length = 3)
    private String currency;

    @Version
    private Long version;

    protected AccountEntity() {
    }

    public AccountEntity(String customerId, BigDecimal balance, String currency) {
        this.customerId = customerId;
        this.balance = balance;
        this.currency = currency;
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

    void updateBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
