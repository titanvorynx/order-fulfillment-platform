package com.platform.payment.domain.model;

import com.platform.payment.domain.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    @Test
    void chargesAccountWhenFundsAreSufficient() {
        Account account = new Account("customer-1", new BigDecimal("100.00"), "EUR");

        account.charge(new BigDecimal("40.00"));

        assertThat(account.getBalance()).isEqualByComparingTo("60.00");
    }

    @Test
    void rejectsChargeWhenFundsAreInsufficient() {
        Account account = new Account("customer-1", new BigDecimal("10.00"), "EUR");

        assertThatThrownBy(() -> account.charge(new BigDecimal("40.00")))
                .isInstanceOf(InsufficientFundsException.class);
    }
}
