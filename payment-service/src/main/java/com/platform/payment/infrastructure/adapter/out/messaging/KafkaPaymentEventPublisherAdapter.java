package com.platform.payment.infrastructure.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.payment.application.port.out.PaymentEventPublisherPort;
import com.platform.payment.infrastructure.adapter.out.messaging.event.PaymentCompletedEvent;
import com.platform.payment.infrastructure.adapter.out.messaging.event.PaymentFailedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class KafkaPaymentEventPublisherAdapter implements PaymentEventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaPaymentEventPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishPaymentCompleted(Long orderId, String providerReference) {
        PaymentCompletedEvent event = new PaymentCompletedEvent(UUID.randomUUID().toString(), Instant.now(),
                orderId, providerReference);
        send(KafkaTopics.PAYMENT_COMPLETED, orderId.toString(), event);
    }

    @Override
    public void publishPaymentFailed(Long orderId, String reason) {
        PaymentFailedEvent event = new PaymentFailedEvent(UUID.randomUUID().toString(), Instant.now(), orderId, reason);
        send(KafkaTopics.PAYMENT_FAILED, orderId.toString(), event);
    }

    private void send(String topic, String key, Object event) {
        try {
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize event for topic " + topic, e);
        }
    }
}
