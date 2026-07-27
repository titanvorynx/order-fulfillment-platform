package com.platform.payment.application.port.out;

import com.platform.payment.domain.model.Account;

import java.util.Optional;

public interface AccountRepositoryPort {

    Optional<Account> findByCustomerId(String customerId);

    Account save(Account account);
}
