package com.platform.inventory.domain.model;

import com.platform.inventory.domain.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockTest {

    @Test
    void reservesStockWhenAvailable() {
        Stock stock = new Stock("widget", 10, 0);

        stock.reserve(4);

        assertThat(stock.getAvailableQuantity()).isEqualTo(6);
        assertThat(stock.getReservedQuantity()).isEqualTo(4);
    }

    @Test
    void rejectsReservationWhenInsufficientStock() {
        Stock stock = new Stock("widget", 2, 0);

        assertThatThrownBy(() -> stock.reserve(5))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void releaseReturnsStockToAvailable() {
        Stock stock = new Stock("widget", 6, 4);

        stock.release(4);

        assertThat(stock.getAvailableQuantity()).isEqualTo(10);
        assertThat(stock.getReservedQuantity()).isEqualTo(0);
    }
}
