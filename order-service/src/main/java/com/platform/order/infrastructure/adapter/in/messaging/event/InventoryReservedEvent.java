package com.platform.order.infrastructure.adapter.in.messaging.event;

import java.time.Instant;

public record InventoryReservedEvent(String eventId, Instant occurredAt, Long orderId) {
}
