package com.andres19r.payflow.wallet.domain;

import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.math.RoundingMode;


public record Money(BigDecimal amount, Currency currency) {

    public Money {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must be a non-null value");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Currency must be a non-null value");
        }
        int actualScale = Math.max(0, amount.stripTrailingZeros().scale());
        try {
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places", e);
        }
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new CurrencyMismatchException("Currencies must match");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new CurrencyMismatchException("Currencies must match");
        }
        if (other.amount.compareTo(this.amount) > 0) {
            throw new InsufficientBalanceException(
                    "Amount to subtract must be less than or equal to the current amount");
        }
        return new Money(this.amount.subtract(other.amount), this.currency);
    }
}
