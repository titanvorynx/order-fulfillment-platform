package com.platform.inventory.application.port.out;

public interface ProcessedEventPort {

    boolean isAlreadyProcessed(String eventId);

    void markProcessed(String eventId);
}
