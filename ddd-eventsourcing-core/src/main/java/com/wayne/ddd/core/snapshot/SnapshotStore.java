package com.wayne.ddd.core.snapshot;

import java.time.LocalDateTime;

public interface SnapshotStore {

    void save(Snapshot snapshot);

    <T extends Snapshot> T get(String aggregateType, String aggregateId, Class<T> clazz);

    default <T extends Snapshot> T get(String aggregateType, String aggregateId, long version, Class<T> clazz) {
        throw new UnsupportedOperationException("This snapshot service does not support querying by version.");
    }

    default <T extends Snapshot> T get(String aggregateType, String aggregateId, LocalDateTime occurredOn, Class<T> clazz) {
        throw new UnsupportedOperationException("This snapshot service does not support querying by time.");
    }
}
