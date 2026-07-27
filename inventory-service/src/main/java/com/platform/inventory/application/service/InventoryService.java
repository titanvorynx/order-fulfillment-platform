package com.platform.inventory.application.service;

import com.platform.inventory.application.port.in.GetStockUseCase;
import com.platform.inventory.application.port.in.ReleaseStockUseCase;
import com.platform.inventory.application.port.in.ReserveStockCommand;
import com.platform.inventory.application.port.in.ReserveStockUseCase;
import com.platform.inventory.application.port.out.InventoryEventPublisherPort;
import com.platform.inventory.application.port.out.ReservationRepositoryPort;
import com.platform.inventory.application.port.out.StockRepositoryPort;
import com.platform.inventory.domain.exception.InsufficientStockException;
import com.platform.inventory.domain.exception.ReservationNotFoundException;
import com.platform.inventory.domain.exception.StockNotFoundException;
import com.platform.inventory.domain.model.Reservation;
import com.platform.inventory.domain.model.Stock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService implements ReserveStockUseCase, ReleaseStockUseCase, GetStockUseCase {

    private final StockRepositoryPort stockRepositoryPort;
    private final ReservationRepositoryPort reservationRepositoryPort;
    private final InventoryEventPublisherPort inventoryEventPublisherPort;

    public InventoryService(StockRepositoryPort stockRepositoryPort,
                             ReservationRepositoryPort reservationRepositoryPort,
                             InventoryEventPublisherPort inventoryEventPublisherPort) {
        this.stockRepositoryPort = stockRepositoryPort;
        this.reservationRepositoryPort = reservationRepositoryPort;
        this.inventoryEventPublisherPort = inventoryEventPublisherPort;
    }

    @Override
    @Transactional
    public void reserve(ReserveStockCommand command) {
        Stock stock = stockRepositoryPort.findByProductId(command.productId())
                .orElseThrow(() -> new StockNotFoundException(command.productId()));

        try {
            stock.reserve(command.quantity());
        } catch (InsufficientStockException e) {
            inventoryEventPublisherPort.publishInventoryRejected(command.orderId(), e.getMessage());
            return;
        }

        stockRepositoryPort.save(stock);
        reservationRepositoryPort.save(Reservation.createNew(command.orderId(), command.productId(), command.quantity()));
        inventoryEventPublisherPort.publishInventoryReserved(command.orderId(), command.customerId(),
                command.amount(), command.currency());
    }

    @Override
    @Transactional
    public void release(Long orderId) {
        Reservation reservation = reservationRepositoryPort.findByOrderId(orderId)
                .orElseThrow(() -> new ReservationNotFoundException(orderId));

        Stock stock = stockRepositoryPort.findByProductId(reservation.getProductId())
                .orElseThrow(() -> new StockNotFoundException(reservation.getProductId()));

        stock.release(reservation.getQuantity());
        reservation.markReleased();

        stockRepositoryPort.save(stock);
        reservationRepositoryPort.save(reservation);
    }

    @Override
    public Stock getByProductId(String productId) {
        return stockRepositoryPort.findByProductId(productId)
                .orElseThrow(() -> new StockNotFoundException(productId));
    }
}
