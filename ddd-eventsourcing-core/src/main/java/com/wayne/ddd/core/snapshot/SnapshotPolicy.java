package com.wayne.ddd.core.snapshot;

import java.time.Duration;
import java.time.LocalDateTime;

public record SnapshotPolicy(
        Boolean enabled,
        int versionThreshold,
        Duration timeThreshold,
        Duration retentionPeriod
) {
    public boolean shouldTrigger(int currentVersion, int lastVersion, LocalDateTime lastTime, LocalDateTime now) {

        if (versionThreshold > 0 && (currentVersion - lastVersion) >= versionThreshold) {
            return true;
        }

        if ((timeThreshold != null && !timeThreshold.isZero()) && (lastTime == null || now.isAfter(lastTime.plus(timeThreshold)))) {
            return true;
        }

        return false;
    }

    public SnapshotPolicy merge(SnapshotPolicy policy) {
        if (policy == null) return this;
        return new SnapshotPolicy(
                policy.getEnabled(this.enabled),
                policy.getVersionThreshold(this.versionThreshold),
                policy.getTimeThreshold(this.timeThreshold),
                policy.getRetentionPeriod(this.retentionPeriod)
        );
    }

    public boolean getEnabled(boolean defaultValue) {
        return enabled != null ? enabled : defaultValue;
    }

    public int getVersionThreshold(int defaultValue) {
        return versionThreshold > 0 ? versionThreshold : defaultValue;
    }

    public Duration getTimeThreshold(Duration defaultValue) {
        return timeThreshold != null ? timeThreshold : defaultValue;
    }

    public Duration getRetentionPeriod(Duration defaultValue) {
        return retentionPeriod != null ? retentionPeriod : defaultValue;
    }
}
