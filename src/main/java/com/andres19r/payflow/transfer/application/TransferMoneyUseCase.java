package com.andres19r.payflow.transfer.application;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;
import com.andres19r.payflow.ledger.domain.LedgerEntryType;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferRepository;
import com.andres19r.payflow.wallet.domain.Wallet;
import com.andres19r.payflow.wallet.domain.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TransferMoneyUseCase {
    private final WalletRepository walletRepository;
    private final TransferRepository transferRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransferMoneyUseCase(WalletRepository walletRepository, TransferRepository transferRepository,
                                LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.transferRepository = transferRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public Transfer execute(UUID sourceWalletId, UUID destinationWalletId, Money amount) {
        Wallet sourceWallet = walletRepository.findById(sourceWalletId).orElseThrow(
                () -> new WalletNotFoundException(sourceWalletId)
        );
        Wallet destinationWallet = walletRepository.findById(destinationWalletId).orElseThrow(
                () -> new WalletNotFoundException(destinationWalletId)
        );
        sourceWallet.validateDebit(amount);
        destinationWallet.validateCredit(amount);

        Transfer transfer = new Transfer(UUID.randomUUID(), sourceWalletId, destinationWalletId, amount);
        sourceWallet.debit(amount);
        destinationWallet.credit(amount);

        LedgerEntry ledgerEntryDebit =
                new LedgerEntry(UUID.randomUUID(), sourceWalletId, transfer.getId(), LedgerEntryType.DEBIT, amount);
        LedgerEntry ledgerEntryCredit =
                new LedgerEntry(UUID.randomUUID(), destinationWalletId, transfer.getId(), LedgerEntryType.CREDIT,
                        amount);
        transfer.complete();

        walletRepository.save(sourceWallet);
        walletRepository.save(destinationWallet);
        transferRepository.save(transfer);
        ledgerEntryRepository.save(ledgerEntryDebit);
        ledgerEntryRepository.save(ledgerEntryCredit);

        return transfer;
    }

}
