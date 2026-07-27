package com.platform.order.domain.exception;

import com.platform.order.domain.model.OrderStatus;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(Long orderId, OrderStatus actual, OrderStatus expected) {
        super("Order " + orderId + " is in state " + actual + ", expected " + expected);
    }
}
