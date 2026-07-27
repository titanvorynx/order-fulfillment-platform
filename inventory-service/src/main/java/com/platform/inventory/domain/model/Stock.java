package com.platform.inventory.domain.model;

import com.platform.inventory.domain.exception.InsufficientStockException;

public class Stock {

    private final String productId;
    private int availableQuantity;
    private int reservedQuantity;

    public Stock(String productId, int availableQuantity, int reservedQuantity) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
    }

    public void reserve(int quantity) {
        if (this.availableQuantity < quantity) {
            throw new InsufficientStockException(this.productId, quantity, this.availableQuantity);
        }
        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
    }

    public void release(int quantity) {
        this.reservedQuantity -= quantity;
        this.availableQuantity += quantity;
    }

    public String getProductId() {
        return productId;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }
}
