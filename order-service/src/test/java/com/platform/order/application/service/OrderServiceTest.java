package com.platform.order.application.service;

import com.platform.order.application.port.in.CreateOrderCommand;
import com.platform.order.application.port.out.OrderEventPublisherPort;
import com.platform.order.application.port.out.OrderRepositoryPort;
import com.platform.order.domain.model.Order;
import com.platform.order.domain.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepositoryPort orderRepositoryPort;
    @Mock
    private OrderEventPublisherPort orderEventPublisherPort;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepositoryPort, orderEventPublisherPort);
    }

    @Test
    void createsOrderAndPublishesOrderCreated() {
        CreateOrderCommand command = new CreateOrderCommand("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        Order saved = Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        when(orderRepositoryPort.save(any(Order.class))).thenReturn(saved);

        Order result = orderService.create(command);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(orderEventPublisherPort).publishOrderCreated(saved);
    }

    @Test
    void movesOrderToAwaitingPaymentWhenInventoryReserved() {
        Order pending = Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        when(orderRepositoryPort.findById(10L)).thenReturn(Optional.of(pending));
        when(orderRepositoryPort.save(any(Order.class))).thenReturn(pending);

        orderService.onInventoryReserved(10L);

        assertThat(pending.getStatus()).isEqualTo(OrderStatus.AWAITING_PAYMENT);
    }

    @Test
    void marksOrderFailedWhenInventoryRejected() {
        Order pending = Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        when(orderRepositoryPort.findById(11L)).thenReturn(Optional.of(pending));
        when(orderRepositoryPort.save(any(Order.class))).thenReturn(pending);

        orderService.onInventoryRejected(11L, "out of stock");

        assertThat(pending.getStatus()).isEqualTo(OrderStatus.FAILED);
        assertThat(pending.getTerminalReason()).isEqualTo("out of stock");
    }

    @Test
    void confirmsOrderWhenPaymentCompletes() {
        Order awaiting = Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        awaiting.markAwaitingPayment();
        when(orderRepositoryPort.findById(12L)).thenReturn(Optional.of(awaiting));
        when(orderRepositoryPort.save(any(Order.class))).thenReturn(awaiting);

        orderService.onPaymentCompleted(12L);

        assertThat(awaiting.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void cancelsOrderAndPublishesCompensatingEventWhenPaymentFails() {
        Order awaiting = Order.createNew("customer-1", "widget", 2, new BigDecimal("20.00"), "EUR");
        awaiting.markAwaitingPayment();
        when(orderRepositoryPort.findById(13L)).thenReturn(Optional.of(awaiting));
        when(orderRepositoryPort.save(any(Order.class))).thenReturn(awaiting);

        orderService.onPaymentFailed(13L, "insufficient funds");

        assertThat(awaiting.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(orderEventPublisherPort).publishOrderCancelled(awaiting, "insufficient funds");
    }
}
