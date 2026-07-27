package com.platform.inventory.application.port.in;

import java.math.BigDecimal;

public record ReserveStockCommand(Long orderId, String productId, int quantity,
                                   String customerId, BigDecimal amount, String currency) {
}
