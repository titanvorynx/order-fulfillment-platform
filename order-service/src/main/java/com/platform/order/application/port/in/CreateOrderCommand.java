package com.platform.order.application.port.in;

import java.math.BigDecimal;

public record CreateOrderCommand(String customerId, String productId, int quantity, BigDecimal amount, String currency) {
}
