package com.andres19r.payflow.transfer.domain.exception;

public class InvalidTransferStatusTransitionException extends RuntimeException {
    public InvalidTransferStatusTransitionException(String message) {
        super(message);
    }
}
