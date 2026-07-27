package com.platform.inventory.application.port.out;

import com.platform.inventory.domain.model.Stock;

import java.util.Optional;

public interface StockRepositoryPort {

    Optional<Stock> findByProductId(String productId);

    Stock save(Stock stock);
}
