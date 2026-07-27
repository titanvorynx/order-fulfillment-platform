package com.platform.inventory.infrastructure.adapter.out.persistence;

import com.platform.inventory.application.port.out.ReservationRepositoryPort;
import com.platform.inventory.domain.model.Reservation;
import com.platform.inventory.domain.model.ReservationStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepositoryPort {

    private final ReservationJpaRepository reservationJpaRepository;

    public ReservationPersistenceAdapter(ReservationJpaRepository reservationJpaRepository) {
        this.reservationJpaRepository = reservationJpaRepository;
    }

    @Override
    public Optional<Reservation> findByOrderId(Long orderId) {
        return reservationJpaRepository.findById(orderId)
                .map(e -> new Reservation(e.getOrderId(), e.getProductId(), e.getQuantity(), e.getStatus(), e.getCreatedAt()));
    }

    @Override
    public Reservation save(Reservation reservation) {
        Optional<ReservationEntity> existing = reservationJpaRepository.findById(reservation.getOrderId());

        ReservationEntity toSave;
        if (existing.isPresent()) {
            ReservationEntity managed = existing.get();
            managed.applyStatus(reservation.getStatus());
            toSave = managed;
        } else {
            toSave = new ReservationEntity(reservation.getOrderId(), reservation.getProductId(),
                    reservation.getQuantity(), reservation.getStatus(), reservation.getCreatedAt());
        }

        ReservationEntity saved = reservationJpaRepository.save(toSave);
        return new Reservation(saved.getOrderId(), saved.getProductId(), saved.getQuantity(), saved.getStatus(), saved.getCreatedAt());
    }
}
