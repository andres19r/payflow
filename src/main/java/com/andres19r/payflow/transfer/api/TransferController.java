package com.andres19r.payflow.transfer.api;

import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.application.TransferMoneyUseCase;
import com.andres19r.payflow.transfer.domain.Transfer;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferMoneyUseCase transferMoneyUseCase;

    public TransferController(TransferMoneyUseCase transferMoneyUseCase) {
        this.transferMoneyUseCase = transferMoneyUseCase;
    }

    private TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(transfer.getId(), transfer.getSourceWalletId(),
                transfer.getDestinationWalletId(), transfer.getAmount().amount(), transfer.getAmount().currency(),
                transfer.getStatus(), transfer.getCreatedAt(), transfer.getCompletedAt());
    }

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@RequestBody @Valid CreateTransferRequest request) {
        Money amount = new Money(request.amount(), request.currency());
        Transfer response = transferMoneyUseCase.execute(request.sourceWalletId(),
                request.destinationWalletId(), amount);
        return new ResponseEntity<>(toResponse(response), HttpStatus.CREATED);
    }
}
