package com.platform.order.infrastructure.adapter.in.web;

import com.platform.order.application.port.in.CreateOrderCommand;
import com.platform.order.application.port.in.CreateOrderUseCase;
import com.platform.order.application.port.in.GetOrderUseCase;
import com.platform.order.domain.model.Order;
import com.platform.order.infrastructure.adapter.in.web.dto.CreateOrderRequest;
import com.platform.order.infrastructure.adapter.in.web.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase, GetOrderUseCase getOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.create(new CreateOrderCommand(
                request.customerId(), request.productId(), request.quantity(), request.amount(), request.currency()));
        return OrderResponse.from(order);
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return OrderResponse.from(getOrderUseCase.getById(id));
    }
}
