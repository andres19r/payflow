package com.andres19r.payflow.transfer.api;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.transfer.domain.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferResponse(
        UUID id,
        UUID sourceWalletId,
        UUID destinationWalletId,
        BigDecimal amount,
        Currency currency,
        TransferStatus status,
        Instant createdAt,
        Instant completedAt
) {
}
