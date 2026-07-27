package com.platform.payment.application.port.out;

public interface PaymentEventPublisherPort {

    void publishPaymentCompleted(Long orderId, String providerReference);

    void publishPaymentFailed(Long orderId, String reason);
}
