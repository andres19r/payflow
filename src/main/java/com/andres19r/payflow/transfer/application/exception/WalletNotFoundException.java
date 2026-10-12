package com.andres19r.payflow.transfer.application.exception;

import java.util.UUID;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException(UUID id) {
        super("Wallet not found with ID: " + id);
    }
}
