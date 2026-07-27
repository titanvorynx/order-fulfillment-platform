package com.platform.order.infrastructure.adapter.in.messaging.event;

import java.time.Instant;

public record PaymentFailedEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
