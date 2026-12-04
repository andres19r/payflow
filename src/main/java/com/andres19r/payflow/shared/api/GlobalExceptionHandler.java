package com.andres19r.payflow.shared.api;

import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.transfer.domain.exception.InvalidTransferStatusTransitionException;
import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;
import com.andres19r.payflow.wallet.domain.exception.InvalidWalletStatusTransitionException;
import com.andres19r.payflow.wallet.domain.exception.WalletNotActiveException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiError> buildErrorResponse(HttpStatus status, String message, HttpServletRequest request) {
        ApiError error = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                 HttpServletRequest request) {
        String message = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse("Request validation failed");
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgumentException(IllegalArgumentException ex,
                                                                   HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<ApiError> handleWalletNotFoundException(WalletNotFoundException ex,
                                                                  HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler({
            InsufficientBalanceException.class,
            WalletNotActiveException.class,
            InvalidWalletStatusTransitionException.class,
            InvalidTransferStatusTransitionException.class
    })
    public ResponseEntity<ApiError> handleDomainConflictExceptions(RuntimeException ex,
                                                                   HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
    }


    @ExceptionHandler(CurrencyMismatchException.class)
    public ResponseEntity<ApiError> handleCurrencyMismatchException(CurrencyMismatchException ex,
                                                                    HttpServletRequest request) {
        return buildErrorResponse(
                HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(),
                request
        );
    }
}
