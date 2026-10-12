package com.andres19r.payflow.transfer.application.support;

import com.andres19r.payflow.ledger.domain.LedgerEntry;
import com.andres19r.payflow.ledger.domain.LedgerEntryRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryLedgerEntryRepository implements LedgerEntryRepository {
    private final List<LedgerEntry> ledgerEntries = new ArrayList<>();

    @Override
    public void save(LedgerEntry entry) {
        ledgerEntries.add(entry);
    }

    public List<LedgerEntry> getSavedLedgerEntries() {
        return ledgerEntries;
    }
}
