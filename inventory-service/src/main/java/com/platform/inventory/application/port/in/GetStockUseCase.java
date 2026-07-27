package com.platform.inventory.application.port.in;

import com.platform.inventory.domain.model.Stock;

public interface GetStockUseCase {

    Stock getByProductId(String productId);
}
