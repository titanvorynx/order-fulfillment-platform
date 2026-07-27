package com.platform.order.infrastructure.adapter.in.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.order.application.port.in.HandleSagaEventUseCase;
import com.platform.order.application.port.out.ProcessedEventPort;
import com.platform.order.infrastructure.adapter.in.messaging.event.InventoryRejectedEvent;
import com.platform.order.infrastructure.adapter.in.messaging.event.InventoryReservedEvent;
import com.platform.order.infrastructure.adapter.in.messaging.event.PaymentCompletedEvent;
import com.platform.order.infrastructure.adapter.in.messaging.event.PaymentFailedEvent;
import com.platform.order.infrastructure.adapter.out.messaging.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class SagaEventListener {

    private static final Logger log = LoggerFactory.getLogger(SagaEventListener.class);

    private final HandleSagaEventUseCase handleSagaEventUseCase;
    private final ProcessedEventPort processedEventPort;
    private final ObjectMapper objectMapper;

    public SagaEventListener(HandleSagaEventUseCase handleSagaEventUseCase,
                              ProcessedEventPort processedEventPort,
                              ObjectMapper objectMapper) {
        this.handleSagaEventUseCase = handleSagaEventUseCase;
        this.processedEventPort = processedEventPort;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_RESERVED, groupId = "order-service")
    public void onInventoryReserved(String payload, Acknowledgment acknowledgment) throws Exception {
        InventoryReservedEvent event = objectMapper.readValue(payload, InventoryReservedEvent.class);
        processIfNew(event.eventId(), () -> handleSagaEventUseCase.onInventoryReserved(event.orderId()));
        acknowledgment.acknowledge();
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_REJECTED, groupId = "order-service")
    public void onInventoryRejected(String payload, Acknowledgment acknowledgment) throws Exception {
        InventoryRejectedEvent event = objectMapper.readValue(payload, InventoryRejectedEvent.class);
        processIfNew(event.eventId(), () -> handleSagaEventUseCase.onInventoryRejected(event.orderId(), event.reason()));
        acknowledgment.acknowledge();
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "order-service")
    public void onPaymentCompleted(String payload, Acknowledgment acknowledgment) throws Exception {
        PaymentCompletedEvent event = objectMapper.readValue(payload, PaymentCompletedEvent.class);
        processIfNew(event.eventId(), () -> handleSagaEventUseCase.onPaymentCompleted(event.orderId()));
        acknowledgment.acknowledge();
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "order-service")
    public void onPaymentFailed(String payload, Acknowledgment acknowledgment) throws Exception {
        PaymentFailedEvent event = objectMapper.readValue(payload, PaymentFailedEvent.class);
        processIfNew(event.eventId(), () -> handleSagaEventUseCase.onPaymentFailed(event.orderId(), event.reason()));
        acknowledgment.acknowledge();
    }

    private void processIfNew(String eventId, Runnable action) {
        if (processedEventPort.isAlreadyProcessed(eventId)) {
            log.info("Skipping already processed event {}", eventId);
            return;
        }
        action.run();
        processedEventPort.markProcessed(eventId);
    }
}
