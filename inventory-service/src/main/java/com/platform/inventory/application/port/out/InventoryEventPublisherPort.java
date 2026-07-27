package com.platform.inventory.application.port.out;

public interface InventoryEventPublisherPort {

    void publishInventoryReserved(Long orderId, String customerId, java.math.BigDecimal amount, String currency);

    void publishInventoryRejected(Long orderId, String reason);
}
