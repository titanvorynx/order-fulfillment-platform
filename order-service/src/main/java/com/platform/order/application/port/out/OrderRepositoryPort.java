package com.platform.order.application.port.out;

import com.platform.order.domain.model.Order;

import java.util.Optional;

public interface OrderRepositoryPort {

    Optional<Order> findById(Long id);

    Order save(Order order);
}
