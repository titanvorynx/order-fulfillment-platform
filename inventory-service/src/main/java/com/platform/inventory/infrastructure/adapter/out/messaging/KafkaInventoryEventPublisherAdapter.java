package com.platform.inventory.infrastructure.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.inventory.application.port.out.InventoryEventPublisherPort;
import com.platform.inventory.infrastructure.adapter.out.messaging.event.InventoryRejectedEvent;
import com.platform.inventory.infrastructure.adapter.out.messaging.event.InventoryReservedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class KafkaInventoryEventPublisherAdapter implements InventoryEventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaInventoryEventPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishInventoryReserved(Long orderId, String customerId, BigDecimal amount, String currency) {
        InventoryReservedEvent event = new InventoryReservedEvent(UUID.randomUUID().toString(), Instant.now(),
                orderId, customerId, amount, currency);
        send(KafkaTopics.INVENTORY_RESERVED, orderId.toString(), event);
    }

    @Override
    public void publishInventoryRejected(Long orderId, String reason) {
        InventoryRejectedEvent event = new InventoryRejectedEvent(UUID.randomUUID().toString(), Instant.now(),
                orderId, reason);
        send(KafkaTopics.INVENTORY_REJECTED, orderId.toString(), event);
    }

    private void send(String topic, String key, Object event) {
        try {
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize event for topic " + topic, e);
        }
    }
}
