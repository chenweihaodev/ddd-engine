package com.wayne.ddd.demo.domain.model;

import com.wayne.ddd.core.domain.EventSourcedAggregateRoot;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.SnapshotMetadata;
import com.wayne.ddd.core.snapshot.Snapshotable;
import com.wayne.ddd.demo.domain.event.WalletCreatedEvent;
import com.wayne.ddd.demo.domain.event.WalletDepositedEvent;
import com.wayne.ddd.demo.domain.event.WalletWithdrawnEvent;
import com.wayne.ddd.demo.domain.exception.InsufficientBalanceException;

import java.math.BigDecimal;

/**
 * 钱包聚合
 */
public class Wallet extends EventSourcedAggregateRoot<WalletId> implements Snapshotable<WalletId> {

    private WalletId id;
    private BigDecimal balance = BigDecimal.ZERO;

    public static Wallet create(WalletId walletId) {
        Wallet wallet = new Wallet();
        wallet.id = walletId;
        wallet.registerEvent(WalletCreatedEvent.of(walletId));
        return wallet;
    }

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException();
        registerEvent(WalletDepositedEvent.of(amount));
    }

    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException();
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }
        registerEvent(WalletWithdrawnEvent.of(amount));
    }

    @Override
    public WalletId getId() {
        return id;
    }

    @Override
    protected void apply(IDomainEvent event) {
        if (event instanceof WalletCreatedEvent createdEvent) {
            this.id = createdEvent.walletId();
        } else if (event instanceof WalletDepositedEvent depositedEvent) {
            this.balance = balance.add(depositedEvent.amount());
        } else if (event instanceof WalletWithdrawnEvent withdrawnEvent) {
            this.balance = balance.subtract(withdrawnEvent.amount());
        }
    }

    @Override
    public Snapshot createSnapshot(SnapshotMetadata metadata) {
        return new WalletSnapshot(metadata, id, balance);
    }

    @Override
    public void restoreFromSnapshot(Snapshot snapshot) {
        if (snapshot instanceof WalletSnapshot walletSnapshot) {
            this.id = walletSnapshot.walletId();
            this.balance = walletSnapshot.balance();
            this.setVersion(snapshot.version());
        }
    }
}
