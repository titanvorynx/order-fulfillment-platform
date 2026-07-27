package com.platform.order.infrastructure.adapter.in.messaging.event;

import java.time.Instant;

public record PaymentCompletedEvent(String eventId, Instant occurredAt, Long orderId, String providerReference) {
}
