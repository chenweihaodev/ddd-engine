package com.wayne.ddd.core.snapshot;

import java.time.LocalDateTime;

/**
 * Metadata of a aggregate snapshot, containing infrastructure-level attributes.
 * Designed as an immutable value object to guarantee thread-safety and snapshot consistency.
 *
 *
 * @param aggregateType The type of the aggregate root, used for snapshot restore.
 * @param aggregateId   The unique identifier of the aggregate root that emitted this snapshot.
 * @param version       The current version of the aggregate when this snapshot is created.
 * @param occurredOn    The exact timestamp when the snapshot was generated.
 */
public record SnapshotMetadata(
        String aggregateType,
        String aggregateId,
        int version,
        LocalDateTime occurredOn
) {
    public static SnapshotMetadata of(String aggregateType, String aggregateId, int version) {
        return new SnapshotMetadata(
                aggregateType,
                aggregateId,
                version,
                LocalDateTime.now()
        );
    }
    public static SnapshotMetadata of(String aggregateType, String aggregateId, int version, LocalDateTime occurredOn) {
        return new SnapshotMetadata(
                aggregateType,
                aggregateId,
                version,
                occurredOn
        );
    }
}
