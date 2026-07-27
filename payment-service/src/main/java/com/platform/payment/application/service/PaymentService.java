package com.platform.payment.application.service;

import com.platform.payment.application.port.in.ChargeCommand;
import com.platform.payment.application.port.in.ChargeUseCase;
import com.platform.payment.application.port.out.AccountRepositoryPort;
import com.platform.payment.application.port.out.PaymentEventPublisherPort;
import com.platform.payment.domain.exception.AccountNotFoundException;
import com.platform.payment.domain.exception.InsufficientFundsException;
import com.platform.payment.domain.model.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService implements ChargeUseCase {

    private final AccountRepositoryPort accountRepositoryPort;
    private final PaymentEventPublisherPort paymentEventPublisherPort;

    public PaymentService(AccountRepositoryPort accountRepositoryPort, PaymentEventPublisherPort paymentEventPublisherPort) {
        this.accountRepositoryPort = accountRepositoryPort;
        this.paymentEventPublisherPort = paymentEventPublisherPort;
    }

    @Override
    @Transactional
    public void charge(ChargeCommand command) {
        Account account = accountRepositoryPort.findByCustomerId(command.customerId())
                .orElseThrow(() -> new AccountNotFoundException(command.customerId()));

        try {
            account.charge(command.amount());
        } catch (InsufficientFundsException e) {
            paymentEventPublisherPort.publishPaymentFailed(command.orderId(), e.getMessage());
            return;
        }

        accountRepositoryPort.save(account);
        paymentEventPublisherPort.publishPaymentCompleted(command.orderId(), UUID.randomUUID().toString());
    }
}
