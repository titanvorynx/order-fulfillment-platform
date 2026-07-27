package com.platform.inventory.domain.exception;

public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(String productId) {
        super("Stock for product " + productId + " not found");
    }
}
