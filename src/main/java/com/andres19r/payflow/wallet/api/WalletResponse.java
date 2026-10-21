package com.andres19r.payflow.wallet.api;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.wallet.domain.WalletStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID customerId,
        BigDecimal balance,
        Currency currency,
        WalletStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
