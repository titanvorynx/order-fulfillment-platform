package com.platform.payment.application.service;

import com.platform.payment.application.port.in.ChargeCommand;
import com.platform.payment.application.port.out.AccountRepositoryPort;
import com.platform.payment.application.port.out.PaymentEventPublisherPort;
import com.platform.payment.domain.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private AccountRepositoryPort accountRepositoryPort;
    @Mock
    private PaymentEventPublisherPort paymentEventPublisherPort;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(accountRepositoryPort, paymentEventPublisherPort);
    }

    @Test
    void chargesAccountAndPublishesPaymentCompleted() {
        Account account = new Account("customer-1", new BigDecimal("100.00"), "EUR");
        when(accountRepositoryPort.findByCustomerId("customer-1")).thenReturn(Optional.of(account));

        paymentService.charge(new ChargeCommand(1L, "customer-1", new BigDecimal("40.00"), "EUR"));

        verify(accountRepositoryPort).save(any(Account.class));
        verify(paymentEventPublisherPort).publishPaymentCompleted(eq(1L), any(String.class));
        verify(paymentEventPublisherPort, never()).publishPaymentFailed(any(), any());
    }

    @Test
    void publishesPaymentFailedWhenFundsAreInsufficient() {
        Account account = new Account("broke-customer", new BigDecimal("5.00"), "EUR");
        when(accountRepositoryPort.findByCustomerId("broke-customer")).thenReturn(Optional.of(account));

        paymentService.charge(new ChargeCommand(2L, "broke-customer", new BigDecimal("40.00"), "EUR"));

        verify(accountRepositoryPort, never()).save(any(Account.class));
        verify(paymentEventPublisherPort).publishPaymentFailed(eq(2L), any(String.class));
    }
}
