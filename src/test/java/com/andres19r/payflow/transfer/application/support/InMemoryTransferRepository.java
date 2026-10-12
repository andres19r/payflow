package com.andres19r.payflow.transfer.application.support;

import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.transfer.domain.TransferRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryTransferRepository implements TransferRepository {
    private final List<Transfer> transfers = new ArrayList<>();

    @Override
    public void save(Transfer transfer) {
        transfers.add(transfer);
    }

    public List<Transfer> getSavedTransfers() {
        return transfers;
    }
}
