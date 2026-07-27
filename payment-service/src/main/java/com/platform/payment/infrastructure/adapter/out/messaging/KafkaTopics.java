package com.platform.payment.infrastructure.adapter.out.messaging;

public final class KafkaTopics {

    public static final String INVENTORY_RESERVED = "inventory.reserved";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";

    private KafkaTopics() {
    }
}
