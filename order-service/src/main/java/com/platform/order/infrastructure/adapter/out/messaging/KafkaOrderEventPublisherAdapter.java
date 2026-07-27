package com.platform.order.infrastructure.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.order.application.port.out.OrderEventPublisherPort;
import com.platform.order.domain.model.Order;
import com.platform.order.infrastructure.adapter.out.messaging.event.OrderCancelledEvent;
import com.platform.order.infrastructure.adapter.out.messaging.event.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class KafkaOrderEventPublisherAdapter implements OrderEventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaOrderEventPublisherAdapter(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishOrderCreated(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(UUID.randomUUID().toString(), Instant.now(), order.getId(),
                order.getCustomerId(), order.getProductId(), order.getQuantity(), order.getAmount(), order.getCurrency());
        send(KafkaTopics.ORDER_CREATED, order.getId().toString(), event);
    }

    @Override
    public void publishOrderCancelled(Order order, String reason) {
        OrderCancelledEvent event = new OrderCancelledEvent(UUID.randomUUID().toString(), Instant.now(),
                order.getId(), reason);
        send(KafkaTopics.ORDER_CANCELLED, order.getId().toString(), event);
    }

    private void send(String topic, String key, Object event) {
        try {
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize event for topic " + topic, e);
        }
    }
}
