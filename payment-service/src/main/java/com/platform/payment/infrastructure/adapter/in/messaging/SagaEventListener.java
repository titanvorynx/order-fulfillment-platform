package com.platform.payment.infrastructure.adapter.in.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.payment.application.port.in.ChargeCommand;
import com.platform.payment.application.port.in.ChargeUseCase;
import com.platform.payment.application.port.out.ProcessedEventPort;
import com.platform.payment.infrastructure.adapter.in.messaging.event.InventoryReservedEvent;
import com.platform.payment.infrastructure.adapter.out.messaging.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class SagaEventListener {

    private static final Logger log = LoggerFactory.getLogger(SagaEventListener.class);

    private final ChargeUseCase chargeUseCase;
    private final ProcessedEventPort processedEventPort;
    private final ObjectMapper objectMapper;

    public SagaEventListener(ChargeUseCase chargeUseCase, ProcessedEventPort processedEventPort, ObjectMapper objectMapper) {
        this.chargeUseCase = chargeUseCase;
        this.processedEventPort = processedEventPort;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_RESERVED, groupId = "payment-service")
    public void onInventoryReserved(String payload, Acknowledgment acknowledgment) throws Exception {
        InventoryReservedEvent event = objectMapper.readValue(payload, InventoryReservedEvent.class);

        if (processedEventPort.isAlreadyProcessed(event.eventId())) {
            log.info("Skipping already processed event {}", event.eventId());
            acknowledgment.acknowledge();
            return;
        }

        chargeUseCase.charge(new ChargeCommand(event.orderId(), event.customerId(), event.amount(), event.currency()));
        processedEventPort.markProcessed(event.eventId());
        acknowledgment.acknowledge();
    }
}
