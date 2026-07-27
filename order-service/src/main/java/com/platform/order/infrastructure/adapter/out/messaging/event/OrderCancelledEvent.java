package com.platform.order.infrastructure.adapter.out.messaging.event;

import java.time.Instant;

public record OrderCancelledEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
