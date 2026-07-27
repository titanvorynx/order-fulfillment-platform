package com.platform.inventory.domain.model;

import java.time.Instant;

public class Reservation {

    private final Long orderId;
    private final String productId;
    private final int quantity;
    private ReservationStatus status;
    private final Instant createdAt;

    public Reservation(Long orderId, String productId, int quantity, ReservationStatus status, Instant createdAt) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static Reservation createNew(Long orderId, String productId, int quantity) {
        return new Reservation(orderId, productId, quantity, ReservationStatus.RESERVED, Instant.now());
    }

    public void markReleased() {
        this.status = ReservationStatus.RELEASED;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
