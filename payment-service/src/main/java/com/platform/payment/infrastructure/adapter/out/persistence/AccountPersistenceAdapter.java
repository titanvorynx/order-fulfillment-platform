package com.platform.payment.infrastructure.adapter.out.persistence;

import com.platform.payment.application.port.out.AccountRepositoryPort;
import com.platform.payment.domain.model.Account;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AccountPersistenceAdapter implements AccountRepositoryPort {

    private final AccountJpaRepository accountJpaRepository;

    public AccountPersistenceAdapter(AccountJpaRepository accountJpaRepository) {
        this.accountJpaRepository = accountJpaRepository;
    }

    @Override
    public Optional<Account> findByCustomerId(String customerId) {
        return accountJpaRepository.findById(customerId)
                .map(e -> new Account(e.getCustomerId(), e.getBalance(), e.getCurrency()));
    }

    @Override
    public Account save(Account account) {
        AccountEntity managed = accountJpaRepository.findById(account.getCustomerId())
                .orElseThrow(() -> new IllegalStateException("Account disappeared during save: " + account.getCustomerId()));
        managed.updateBalance(account.getBalance());
        AccountEntity saved = accountJpaRepository.save(managed);
        return new Account(saved.getCustomerId(), saved.getBalance(), saved.getCurrency());
    }
}
