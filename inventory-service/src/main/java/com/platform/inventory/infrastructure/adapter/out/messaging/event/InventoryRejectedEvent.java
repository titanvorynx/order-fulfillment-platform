package com.platform.inventory.infrastructure.adapter.out.messaging.event;

import java.time.Instant;

public record InventoryRejectedEvent(String eventId, Instant occurredAt, Long orderId, String reason) {
}
