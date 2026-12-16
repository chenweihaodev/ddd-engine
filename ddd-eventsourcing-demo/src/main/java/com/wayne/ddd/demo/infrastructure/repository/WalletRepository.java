package com.wayne.ddd.demo.infrastructure.repository;

import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.repository.EventStore;
import com.wayne.ddd.demo.domain.model.Wallet;
import com.wayne.ddd.demo.domain.model.WalletId;
import com.wayne.ddd.demo.domain.model.WalletSnapshot;
import com.wayne.ddd.starter.reposiroty.SnapshotableEventSourcedRepository;
import com.wayne.ddd.starter.snapshot.SnapshotManager;
import org.springframework.stereotype.Repository;

@Repository
public class WalletRepository extends SnapshotableEventSourcedRepository<Wallet, WalletId> {

    public WalletRepository(EventStore eventStore, DomainEventPublisher eventPublisher, SnapshotManager snapshotManager) {
        super(eventStore, eventPublisher, Wallet.class, Wallet::new, WalletSnapshot.class, snapshotManager);
    }
}
