package com.wayne.ddd.core.snapshot;

import com.wayne.ddd.core.domain.BaseId;
import com.wayne.ddd.core.domain.IAggregateRoot;

public interface Snapshotable<ID extends BaseId<?>> extends IAggregateRoot<ID> {

    /**
     * Creates a snapshot of the current aggregate state.
     *
     * @return the snapshot object
     */
    default Snapshot createSnapshot() {
        return createSnapshot(SnapshotMetadata.of(this.getClass().getSimpleName(), getId().getValue().toString(), getVersion()));
    }

    Snapshot createSnapshot(SnapshotMetadata metadata);

    /**
     * Restores the aggregate's state from a snapshot.
     * Subclasses must override this to extract data from their specific Snapshot implementation.
     *
     * @param snapshot the snapshot object
     */
    void restoreFromSnapshot(Snapshot snapshot);
}
