package com.platform.order.infrastructure.adapter.in.messaging.event;

import java.time.Instant;

public record InventoryRejectedEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
