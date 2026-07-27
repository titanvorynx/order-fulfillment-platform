package com.platform.inventory.infrastructure.adapter.in.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.inventory.application.port.in.ReleaseStockUseCase;
import com.platform.inventory.application.port.in.ReserveStockCommand;
import com.platform.inventory.application.port.in.ReserveStockUseCase;
import com.platform.inventory.application.port.out.ProcessedEventPort;
import com.platform.inventory.infrastructure.adapter.in.messaging.event.OrderCancelledEvent;
import com.platform.inventory.infrastructure.adapter.in.messaging.event.OrderCreatedEvent;
import com.platform.inventory.infrastructure.adapter.out.messaging.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class SagaEventListener {

    private static final Logger log = LoggerFactory.getLogger(SagaEventListener.class);

    private final ReserveStockUseCase reserveStockUseCase;
    private final ReleaseStockUseCase releaseStockUseCase;
    private final ProcessedEventPort processedEventPort;
    private final ObjectMapper objectMapper;

    public SagaEventListener(ReserveStockUseCase reserveStockUseCase,
                              ReleaseStockUseCase releaseStockUseCase,
                              ProcessedEventPort processedEventPort,
                              ObjectMapper objectMapper) {
        this.reserveStockUseCase = reserveStockUseCase;
        this.releaseStockUseCase = releaseStockUseCase;
        this.processedEventPort = processedEventPort;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "inventory-service")
    public void onOrderCreated(String payload, Acknowledgment acknowledgment) throws Exception {
        OrderCreatedEvent event = objectMapper.readValue(payload, OrderCreatedEvent.class);
        processIfNew(event.eventId(), () -> reserveStockUseCase.reserve(new ReserveStockCommand(
                event.orderId(), event.productId(), event.quantity(), event.customerId(), event.amount(), event.currency())));
        acknowledgment.acknowledge();
    }

    @KafkaListener(topics = KafkaTopics.ORDER_CANCELLED, groupId = "inventory-service")
    public void onOrderCancelled(String payload, Acknowledgment acknowledgment) throws Exception {
        OrderCancelledEvent event = objectMapper.readValue(payload, OrderCancelledEvent.class);
        processIfNew(event.eventId(), () -> releaseStockUseCase.release(event.orderId()));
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
