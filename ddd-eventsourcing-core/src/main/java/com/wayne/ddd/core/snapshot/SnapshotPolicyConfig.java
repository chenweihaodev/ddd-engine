package com.wayne.ddd.core.snapshot;

import java.time.Duration;

public record SnapshotPolicyConfig(
        SnapshotPolicy cache,
        SnapshotPolicy persistent
) {
    public static SnapshotPolicyConfig defaultConfig() {
        return new SnapshotPolicyConfig(
                new SnapshotPolicy(true, 50, Duration.ZERO, Duration.ofDays(7)),
                new SnapshotPolicy(false, 0, Duration.ofDays(1), Duration.ZERO)
        );
    }
}
