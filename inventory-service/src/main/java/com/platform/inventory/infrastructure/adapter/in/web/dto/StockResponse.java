package com.platform.inventory.infrastructure.adapter.in.web.dto;

import com.platform.inventory.domain.model.Stock;

public record StockResponse(String productId, int availableQuantity, int reservedQuantity) {

    public static StockResponse from(Stock stock) {
        return new StockResponse(stock.getProductId(), stock.getAvailableQuantity(), stock.getReservedQuantity());
    }
}
