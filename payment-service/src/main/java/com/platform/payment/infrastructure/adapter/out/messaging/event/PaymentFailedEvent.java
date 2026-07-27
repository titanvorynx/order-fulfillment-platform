package com.platform.payment.infrastructure.adapter.out.messaging.event;

import java.time.Instant;

public record PaymentFailedEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
