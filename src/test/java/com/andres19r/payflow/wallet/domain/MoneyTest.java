package com.andres19r.payflow.wallet.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class MoneyTest {
    @Test
    void shouldCreateMoneyWithValidAmountAndCurrency() {
        Money money = new Money(new BigDecimal("100.00"), Currency.BOB);

        assertEquals(new BigDecimal("100.00"), money.amount());
        assertEquals(Currency.BOB, money.currency());
    }

    @Test
    void shouldNotAllowNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(new BigDecimal("-1.00"), Currency.BOB);
        });
    }

    @Test
    void shouldNotAllowNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(null, Currency.BOB);
        });
    }

    @Test
    void shouldAllowZeroAmount() {
        Money money = new Money(BigDecimal.ZERO, Currency.BOB);
        assertEquals(new BigDecimal("0.00"), money.amount());
        assertEquals(Currency.BOB, money.currency());
    }

    @Test
    void shouldNotAllowNullCurrency() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(new BigDecimal("100.00"), null);
        });
    }

    @Test
    void shouldAddMoneyWithSameCurrency() {
        Money money1 = new Money(new BigDecimal("100.00"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("50.00"), Currency.BOB);

        Money result = money1.add(money2);

        assertEquals(new BigDecimal("150.00"), result.amount());
        assertEquals(Currency.BOB, result.currency());
    }

    @Test
    void shouldNotAddMoneyWithDifferentCurrency() {
        Money money1 = new Money(new BigDecimal("100.00"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("50.00"), Currency.USD);

        assertThrows(CurrencyMismatchException.class, () -> {
            money1.add(money2);
        });
    }

    @Test
    void shouldSubtractMoneyWithSameCurrency() {
        Money money1 = new Money(new BigDecimal("100.00"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("50.00"), Currency.BOB);

        Money result = money1.subtract(money2);

        assertEquals(new BigDecimal("50.00"), result.amount());
        assertEquals(Currency.BOB, result.currency());
    }

    @Test
    void shouldNotSubtractMoreThanAvailableAmount() {
        Money money1 = new Money(new BigDecimal("100.00"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("150.00"), Currency.BOB);

        assertThrows(InsufficientBalanceException.class, () -> {
            money1.subtract(money2);
        });
    }

    @Test
    void shouldExploreBigDecimalEquality() {
        Money first = new Money(new BigDecimal("10.0"), Currency.BOB);
        Money second = new Money(new BigDecimal("10.00"), Currency.BOB);

        assertEquals(first, second);
    }

    @Test
    void shouldConvertMoneyDecimalsToTwoPlaces() {
        Money money1 = new Money(new BigDecimal("10"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("10.5"), Currency.BOB);
        Money money3 = new Money(new BigDecimal("10.50"), Currency.BOB);
        Money money4 = new Money(new BigDecimal("10.500"), Currency.BOB);

        assertEquals(new BigDecimal("10.00"), money1.amount());
        assertEquals(new BigDecimal("10.50"), money2.amount());
        assertEquals(new BigDecimal("10.50"), money3.amount());
        assertEquals(new BigDecimal("10.50"), money4.amount());
    }

    @Test
    void shouldNotConvertMoneyDecimalsIfCannotRound() {
        assertThrows(IllegalArgumentException.class, () -> {
            Money money = new Money(new BigDecimal("10.123"), Currency.BOB);
        });
    }

    @Test
    void shouldAddMoneyWithDifferentDecimalPlaces() {
        Money money1 = new Money(new BigDecimal("100.00"), Currency.BOB);
        Money money2 = new Money(new BigDecimal("50.5"), Currency.BOB);

        Money result = money1.add(money2);

        assertEquals(new BigDecimal("150.50"), result.amount());
        assertEquals(Currency.BOB, result.currency());
    }
}
