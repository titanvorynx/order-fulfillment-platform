package com.platform.payment.infrastructure.adapter.out.persistence;

import com.platform.payment.application.port.out.ProcessedEventPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ProcessedEventAdapter implements ProcessedEventPort {

    private final ProcessedEventJpaRepository processedEventJpaRepository;

    public ProcessedEventAdapter(ProcessedEventJpaRepository processedEventJpaRepository) {
        this.processedEventJpaRepository = processedEventJpaRepository;
    }

    @Override
    public boolean isAlreadyProcessed(String eventId) {
        return processedEventJpaRepository.existsById(eventId);
    }

    @Override
    public void markProcessed(String eventId) {
        processedEventJpaRepository.save(new ProcessedEventEntity(eventId, Instant.now()));
    }
}
