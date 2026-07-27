package com.platform.inventory.infrastructure.adapter.in.web;

import com.platform.inventory.application.port.in.GetStockUseCase;
import com.platform.inventory.infrastructure.adapter.in.web.dto.StockResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stock")
public class StockController {

    private final GetStockUseCase getStockUseCase;

    public StockController(GetStockUseCase getStockUseCase) {
        this.getStockUseCase = getStockUseCase;
    }

    @GetMapping("/{productId}")
    public StockResponse getByProductId(@PathVariable String productId) {
        return StockResponse.from(getStockUseCase.getByProductId(productId));
    }
}
