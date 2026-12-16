package com.wayne.ddd.starter.reposiroty;

import com.wayne.ddd.core.domain.BaseId;
import com.wayne.ddd.core.domain.EventSourcedAggregateRoot;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.repository.EventStore;
import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.Snapshotable;
import com.wayne.ddd.starter.snapshot.SnapshotManager;

import java.time.LocalDateTime;
import java.util.function.Supplier;

public abstract class SnapshotableEventSourcedRepository<T extends EventSourcedAggregateRoot<ID>, ID extends BaseId<?>> extends AbstractEventSourcedRepository<T, ID> {

    private final Class<? extends Snapshot> snapshotType;
    private final SnapshotManager snapshotManager;

    public SnapshotableEventSourcedRepository(EventStore eventStore,
                                              DomainEventPublisher eventPublisher,
                                              Class<T> aggregateType,
                                              Supplier<T> aggregateFactory,
                                              Class<? extends Snapshot> snapshotType,
                                              SnapshotManager snapshotManager
    ) {
        super(eventStore, eventPublisher, aggregateType, aggregateFactory);
        this.snapshotType = snapshotType;
        this.snapshotManager = snapshotManager;
    }

    @Override
    public void save(T aggregate) {
        super.save(aggregate);
        if (aggregate instanceof Snapshotable<?> snapshotable) {
            snapshotManager.tryCreatePersistentSnapshot(snapshotable, snapshotType);
        }
    }

    @Override
    public T findById(ID id) {
        String aggregateTypeName = aggregateType.getSimpleName();
        String aggregateId = id.getValue().toString();
        Snapshot snapshot = snapshotManager.getLatest(aggregateTypeName, aggregateId, snapshotType);
        return restore(id, snapshot, Integer.MAX_VALUE, LocalDateTime.now());
    }

    @Override
    public T findById(ID id, LocalDateTime occurredOn) {
        String aggregateTypeName = aggregateType.getSimpleName();
        String aggregateId = id.getValue().toString();
        Snapshot snapshot = snapshotManager.getByOccurredTime(aggregateTypeName, aggregateId, occurredOn, snapshotType);
        return restore(id, snapshot, Integer.MAX_VALUE, occurredOn);
    }

    @Override
    public T findById(ID id, int version) {
        String aggregateTypeName = aggregateType.getSimpleName();
        String aggregateId = id.getValue().toString();
        Snapshot snapshot = snapshotManager.getByVersion(aggregateTypeName, aggregateId, version, snapshotType);
        return restore(id, snapshot, version, LocalDateTime.now());
    }

    protected T restore(ID id, Snapshot snapshot, int toVersion, LocalDateTime occurredOn) {
        T aggregate = aggregateFactory.get();
        int fromVersion = 0;

        if (aggregate instanceof Snapshotable<?> snapshotable && snapshot != null) {
            snapshotable.restoreFromSnapshot(snapshot);
            fromVersion = snapshot.version() + 1;
        }

        if (replay(aggregate, id, fromVersion, toVersion, occurredOn) == null && snapshot == null) {
            return null;
        }

        if (aggregate instanceof Snapshotable<?> snapshotable) {
            snapshotManager.tryCreateCacheSnapshot(snapshotable, snapshot);
        }
        return aggregate;
    }

}
