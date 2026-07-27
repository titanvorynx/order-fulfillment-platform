package com.platform.order.infrastructure.adapter.out.persistence;

import com.platform.order.application.port.out.OrderRepositoryPort;
import com.platform.order.domain.model.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository orderJpaRepository;

    public OrderPersistenceAdapter(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderJpaRepository.findById(id).map(OrderMapper::toDomain);
    }

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            OrderEntity created = orderJpaRepository.save(OrderMapper.toEntity(order));
            return OrderMapper.toDomain(created);
        }

        OrderEntity managed = orderJpaRepository.findById(order.getId())
                .orElseThrow(() -> new IllegalStateException("Order disappeared during save: " + order.getId()));
        managed.applyState(order.getStatus(), order.getTerminalReason());
        return OrderMapper.toDomain(orderJpaRepository.save(managed));
    }
}
