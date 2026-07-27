package com.platform.order.application.port.out;

import com.platform.order.domain.model.Order;

public interface OrderEventPublisherPort {

    void publishOrderCreated(Order order);

    void publishOrderCancelled(Order order, String reason);
}
