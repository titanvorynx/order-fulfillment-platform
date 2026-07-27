package com.platform.order.domain.model;

import com.platform.order.domain.exception.InvalidOrderStateException;

import java.math.BigDecimal;
import java.time.Instant;

public class Order {

    private final Long id;
    private final String customerId;
    private final String productId;
    private final int quantity;
    private final BigDecimal amount;
    private final String currency;
    private OrderStatus status;
    private String terminalReason;
    private final Instant createdAt;

    public Order(Long id, String customerId, String productId, int quantity, BigDecimal amount, String currency,
                 OrderStatus status, String terminalReason, Instant createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.terminalReason = terminalReason;
        this.createdAt = createdAt;
    }

    public static Order createNew(String customerId, String productId, int quantity, BigDecimal amount, String currency) {
        return new Order(null, customerId, productId, quantity, amount, currency, OrderStatus.PENDING, null, Instant.now());
    }

    public void markAwaitingPayment() {
        requireStatus(OrderStatus.PENDING);
        this.status = OrderStatus.AWAITING_PAYMENT;
    }

    public void markFailed(String reason) {
        requireStatus(OrderStatus.PENDING);
        this.status = OrderStatus.FAILED;
        this.terminalReason = reason;
    }

    public void markConfirmed() {
        requireStatus(OrderStatus.AWAITING_PAYMENT);
        this.status = OrderStatus.CONFIRMED;
    }

    public void markCancelled(String reason) {
        requireStatus(OrderStatus.AWAITING_PAYMENT);
        this.status = OrderStatus.CANCELLED;
        this.terminalReason = reason;
    }

    private void requireStatus(OrderStatus expected) {
        if (this.status != expected) {
            throw new InvalidOrderStateException(this.id, this.status, expected);
        }
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getTerminalReason() {
        return terminalReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
