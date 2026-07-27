package com.platform.order.infrastructure.adapter.in.web.dto;

import com.platform.order.domain.model.Order;
import com.platform.order.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(Long id, String customerId, String productId, int quantity, BigDecimal amount,
                             String currency, OrderStatus status, String terminalReason, Instant createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getProductId(), order.getQuantity(),
                order.getAmount(), order.getCurrency(), order.getStatus(), order.getTerminalReason(), order.getCreatedAt());
    }
}
