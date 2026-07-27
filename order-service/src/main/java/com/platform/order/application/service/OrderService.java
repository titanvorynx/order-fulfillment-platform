package com.platform.order.application.service;

import com.platform.order.application.port.in.*;
import com.platform.order.application.port.out.OrderEventPublisherPort;
import com.platform.order.application.port.out.OrderRepositoryPort;
import com.platform.order.domain.exception.OrderNotFoundException;
import com.platform.order.domain.model.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService implements CreateOrderUseCase, GetOrderUseCase, HandleSagaEventUseCase {

    private final OrderRepositoryPort orderRepositoryPort;
    private final OrderEventPublisherPort orderEventPublisherPort;

    public OrderService(OrderRepositoryPort orderRepositoryPort, OrderEventPublisherPort orderEventPublisherPort) {
        this.orderRepositoryPort = orderRepositoryPort;
        this.orderEventPublisherPort = orderEventPublisherPort;
    }

    @Override
    @Transactional
    public Order create(CreateOrderCommand command) {
        Order order = orderRepositoryPort.save(
                Order.createNew(command.customerId(), command.productId(), command.quantity(),
                        command.amount(), command.currency()));
        orderEventPublisherPort.publishOrderCreated(order);
        return order;
    }

    @Override
    public Order getById(Long id) {
        return orderRepositoryPort.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    @Transactional
    public void onInventoryReserved(Long orderId) {
        Order order = orderRepositoryPort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markAwaitingPayment();
        orderRepositoryPort.save(order);
    }

    @Override
    @Transactional
    public void onInventoryRejected(Long orderId, String reason) {
        Order order = orderRepositoryPort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markFailed(reason);
        orderRepositoryPort.save(order);
    }

    @Override
    @Transactional
    public void onPaymentCompleted(Long orderId) {
        Order order = orderRepositoryPort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markConfirmed();
        orderRepositoryPort.save(order);
    }

    @Override
    @Transactional
    public void onPaymentFailed(Long orderId, String reason) {
        Order order = orderRepositoryPort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.markCancelled(reason);
        orderRepositoryPort.save(order);
        orderEventPublisherPort.publishOrderCancelled(order, reason);
    }
}
