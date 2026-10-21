package com.andres19r.payflow.wallet.api;

import com.andres19r.payflow.wallet.application.CreateWalletUseCase;
import com.andres19r.payflow.wallet.application.GetWalletByIdUseCase;
import com.andres19r.payflow.wallet.domain.Wallet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {
    private final CreateWalletUseCase createWalletUseCase;
    private final GetWalletByIdUseCase getWalletByIdUseCase;

    public WalletController(CreateWalletUseCase createWalletUseCase, GetWalletByIdUseCase getWalletByIdUseCase) {
        this.createWalletUseCase = createWalletUseCase;
        this.getWalletByIdUseCase = getWalletByIdUseCase;
    }

    private WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getCustomerId(),
                wallet.getBalance().amount(),
                wallet.getCurrency(),
                wallet.getStatus(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(@RequestBody @Valid CreateWalletRequest request) {
        var wallet = createWalletUseCase.execute(request.customerId());
        return new ResponseEntity<>(toResponse(wallet), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WalletResponse> getWalletById(@PathVariable UUID id) {
        var wallet = getWalletByIdUseCase.execute(id);
        return ResponseEntity.ok(toResponse(wallet));
    }
}
