package com.platform.inventory.application.service;

import com.platform.inventory.application.port.in.ReserveStockCommand;
import com.platform.inventory.application.port.out.InventoryEventPublisherPort;
import com.platform.inventory.application.port.out.ReservationRepositoryPort;
import com.platform.inventory.application.port.out.StockRepositoryPort;
import com.platform.inventory.domain.model.Reservation;
import com.platform.inventory.domain.model.ReservationStatus;
import com.platform.inventory.domain.model.Stock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private StockRepositoryPort stockRepositoryPort;
    @Mock
    private ReservationRepositoryPort reservationRepositoryPort;
    @Mock
    private InventoryEventPublisherPort inventoryEventPublisherPort;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(stockRepositoryPort, reservationRepositoryPort, inventoryEventPublisherPort);
    }

    @Test
    void reservesStockAndPublishesReservedEvent() {
        Stock stock = new Stock("widget", 10, 0);
        when(stockRepositoryPort.findByProductId("widget")).thenReturn(Optional.of(stock));

        ReserveStockCommand command = new ReserveStockCommand(1L, "widget", 3, "customer-1", new BigDecimal("30.00"), "EUR");
        inventoryService.reserve(command);

        verify(stockRepositoryPort).save(any(Stock.class));
        verify(reservationRepositoryPort).save(any(Reservation.class));
        verify(inventoryEventPublisherPort).publishInventoryReserved(1L, "customer-1", new BigDecimal("30.00"), "EUR");
        verify(inventoryEventPublisherPort, never()).publishInventoryRejected(any(), any());
    }

    @Test
    void publishesRejectedEventWhenStockIsInsufficient() {
        Stock stock = new Stock("widget", 1, 0);
        when(stockRepositoryPort.findByProductId("widget")).thenReturn(Optional.of(stock));

        ReserveStockCommand command = new ReserveStockCommand(2L, "widget", 5, "customer-1", new BigDecimal("50.00"), "EUR");
        inventoryService.reserve(command);

        verify(stockRepositoryPort, never()).save(any(Stock.class));
        verify(reservationRepositoryPort, never()).save(any(Reservation.class));
        verify(inventoryEventPublisherPort).publishInventoryRejected(eq(2L), any(String.class));
    }

    @Test
    void releasesReservationAndReturnsStock() {
        Reservation reservation = new Reservation(3L, "widget", 4, ReservationStatus.RESERVED, Instant.now());
        Stock stock = new Stock("widget", 6, 4);

        when(reservationRepositoryPort.findByOrderId(3L)).thenReturn(Optional.of(reservation));
        when(stockRepositoryPort.findByProductId("widget")).thenReturn(Optional.of(stock));

        inventoryService.release(3L);

        verify(stockRepositoryPort).save(any(Stock.class));
        verify(reservationRepositoryPort).save(any(Reservation.class));
    }
}
