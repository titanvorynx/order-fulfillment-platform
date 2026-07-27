package com.platform.order.infrastructure.adapter.out.persistence;

import com.platform.order.domain.model.Order;

final class OrderMapper {

    private OrderMapper() {
    }

    static Order toDomain(OrderEntity entity) {
        return new Order(entity.getId(), entity.getCustomerId(), entity.getProductId(), entity.getQuantity(),
                entity.getAmount(), entity.getCurrency(), entity.getStatus(), entity.getTerminalReason(), entity.getCreatedAt());
    }

    static OrderEntity toEntity(Order order) {
        return new OrderEntity(order.getId(), order.getCustomerId(), order.getProductId(), order.getQuantity(),
                order.getAmount(), order.getCurrency(), order.getStatus(), order.getTerminalReason(), order.getCreatedAt());
    }
}
