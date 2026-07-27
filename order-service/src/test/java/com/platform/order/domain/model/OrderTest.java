package com.platform.order.domain.model;

import com.platform.order.domain.exception.InvalidOrderStateException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private Order newOrder() {
        return Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
    }

    @Test
    void movesFromPendingToAwaitingPayment() {
        Order order = newOrder();

        order.markAwaitingPayment();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.AWAITING_PAYMENT);
    }

    @Test
    void movesFromAwaitingPaymentToConfirmed() {
        Order order = newOrder();
        order.markAwaitingPayment();

        order.markConfirmed();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void movesFromAwaitingPaymentToCancelledWithReason() {
        Order order = newOrder();
        order.markAwaitingPayment();

        order.markCancelled("payment declined");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getTerminalReason()).isEqualTo("payment declined");
    }

    @Test
    void movesFromPendingToFailedWithReason() {
        Order order = newOrder();

        order.markFailed("out of stock");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.FAILED);
        assertThat(order.getTerminalReason()).isEqualTo("out of stock");
    }

    @Test
    void rejectsConfirmBeforeAwaitingPayment() {
        Order order = newOrder();

        assertThatThrownBy(order::markConfirmed)
                .isInstanceOf(InvalidOrderStateException.class);
    }
}
