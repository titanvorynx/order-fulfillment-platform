package com.platform.order.application.port.in;

public interface HandleSagaEventUseCase {

    void onInventoryReserved(Long orderId);

    void onInventoryRejected(Long orderId, String reason);

    void onPaymentCompleted(Long orderId);

    void onPaymentFailed(Long orderId, String reason);
}
