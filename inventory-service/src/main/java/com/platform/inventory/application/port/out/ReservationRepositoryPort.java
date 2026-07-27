package com.platform.inventory.application.port.out;

import com.platform.inventory.domain.model.Reservation;

import java.util.Optional;

public interface ReservationRepositoryPort {

    Optional<Reservation> findByOrderId(Long orderId);

    Reservation save(Reservation reservation);
}
