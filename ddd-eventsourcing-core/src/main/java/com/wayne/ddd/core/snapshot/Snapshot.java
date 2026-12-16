package com.wayne.ddd.core.snapshot;

import java.time.LocalDateTime;

/**
 * Marker interface for all aggregate snapshots.
 */
public interface Snapshot {

    SnapshotMetadata metadata();

    default String aggregateType() {
        return metadata().aggregateType();
    }

    default String aggregateId() {
        return metadata().aggregateId();
    }

    default int version() {
        return metadata().version();
    }

    default LocalDateTime occurredOn() {
        return metadata().occurredOn();
    }
}
