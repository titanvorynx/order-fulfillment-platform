package com.platform.inventory.infrastructure.adapter.out.persistence;

import com.platform.inventory.application.port.out.StockRepositoryPort;
import com.platform.inventory.domain.model.Stock;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StockPersistenceAdapter implements StockRepositoryPort {

    private final StockJpaRepository stockJpaRepository;

    public StockPersistenceAdapter(StockJpaRepository stockJpaRepository) {
        this.stockJpaRepository = stockJpaRepository;
    }

    @Override
    public Optional<Stock> findByProductId(String productId) {
        return stockJpaRepository.findById(productId)
                .map(e -> new Stock(e.getProductId(), e.getAvailableQuantity(), e.getReservedQuantity()));
    }

    @Override
    public Stock save(Stock stock) {
        StockEntity managed = stockJpaRepository.findById(stock.getProductId())
                .orElseThrow(() -> new IllegalStateException("Stock disappeared during save: " + stock.getProductId()));
        managed.applyQuantities(stock.getAvailableQuantity(), stock.getReservedQuantity());
        StockEntity saved = stockJpaRepository.save(managed);
        return new Stock(saved.getProductId(), saved.getAvailableQuantity(), saved.getReservedQuantity());
    }
}
