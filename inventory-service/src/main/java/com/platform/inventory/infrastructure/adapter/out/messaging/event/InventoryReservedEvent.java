package com.platform.inventory.infrastructure.adapter.out.messaging.event;

import java.math.BigDecimal;
import java.time.Instant;

public record InventoryReservedEvent(String eventId, Instant occurredAt, Long orderId, String customerId,
                                      BigDecimal amount, String currency) {
}
