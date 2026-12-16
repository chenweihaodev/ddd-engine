package com.wayne.ddd.demo.domain.model;

import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.SnapshotMetadata;

import java.math.BigDecimal;

public record WalletSnapshot (
        SnapshotMetadata metadata, WalletId walletId, BigDecimal balance
) implements Snapshot {

    @Override
    public SnapshotMetadata metadata() {
        return metadata;
    }
}
