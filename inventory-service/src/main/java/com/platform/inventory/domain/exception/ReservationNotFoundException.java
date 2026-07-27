package com.platform.inventory.domain.exception;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(Long orderId) {
        super("Reservation for order " + orderId + " not found");
    }
}
