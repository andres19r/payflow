package com.andres19r.payflow.wallet.api;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record CreateWalletRequest(@NotNull UUID customerId) {
}
