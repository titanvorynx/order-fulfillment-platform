package com.platform.inventory.infrastructure.adapter.in.messaging.event;

import java.time.Instant;

public record OrderCancelledEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
