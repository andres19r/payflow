package com.andres19r.payflow.wallet.domain.exception;

public class InvalidWalletStatusTransitionException extends RuntimeException {
    public InvalidWalletStatusTransitionException(String message) {
        super(message);
    }
}
