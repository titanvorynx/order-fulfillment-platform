package com.platform.payment.infrastructure.adapter.out.messaging.event;

import java.time.Instant;

public record PaymentCompletedEvent(String eventId, Instant occurredAt, Long orderId, String providerReference) {
}
