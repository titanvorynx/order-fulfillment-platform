package com.platform.order.application.port.in;

import com.platform.order.domain.model.Order;

public interface GetOrderUseCase {

    Order getById(Long id);
}
