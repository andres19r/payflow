package com.andres19r.payflow.transfer.api;

import com.andres19r.payflow.shared.domain.Currency;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record CreateTransferRequest(
        @NotNull UUID sourceWalletId,
        @NotNull UUID destinationWalletId,
        @NotNull BigDecimal amount,
        @NotNull Currency currency
) {
}
