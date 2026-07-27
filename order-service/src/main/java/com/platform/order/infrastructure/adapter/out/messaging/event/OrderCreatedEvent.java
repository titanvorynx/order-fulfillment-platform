package com.platform.order.infrastructure.adapter.out.messaging.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedEvent(String eventId, Instant occurredAt, Long orderId, String customerId,
                                 String productId, int quantity, BigDecimal amount, String currency) {
}
