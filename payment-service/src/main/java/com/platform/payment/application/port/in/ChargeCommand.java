package com.platform.payment.application.port.in;

import java.math.BigDecimal;

public record ChargeCommand(Long orderId, String customerId, BigDecimal amount, String currency) {
}
