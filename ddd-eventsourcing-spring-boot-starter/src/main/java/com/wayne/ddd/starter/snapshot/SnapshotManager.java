package com.wayne.ddd.starter.snapshot;

import com.wayne.ddd.core.snapshot.*;
import com.wayne.ddd.starter.snapshot.annotation.CacheSnapshot;
import com.wayne.ddd.starter.snapshot.annotation.PersistentSnapshot;

import java.time.LocalDateTime;

public class SnapshotManager {

    private final @CacheSnapshot SnapshotStore cacheService;
    private final @PersistentSnapshot SnapshotStore persistentService;
    private final SnapshotPolicyProvider policyProvider;

    public SnapshotManager(SnapshotStore cacheService, SnapshotStore persistentService, SnapshotPolicyProvider policyProvider) {
        this.cacheService = cacheService;
        this.persistentService = persistentService;
        this.policyProvider = policyProvider;
    }

    public void tryCreatePersistentSnapshot(Snapshotable<?> aggregate, Class<? extends Snapshot> snapshotType) {
        if (persistentService == null) return;
        String aggregateType = aggregate.getClass().getSimpleName();

        SnapshotPolicy policy = policyProvider.getPolicyFor(aggregateType).persistent();
        if (!policy.enabled()) return;

        Snapshot lastSnapshot = persistentService.get(aggregateType, aggregate.getId().getValue().toString(), snapshotType);
        int lastVersion = lastSnapshot == null ? 0 : lastSnapshot.version();
        if (lastVersion == aggregate.getVersion()) return;

        LocalDateTime lastTime = lastSnapshot == null ? null : lastSnapshot.occurredOn();
        if (policy.shouldTrigger(aggregate.getVersion(), lastVersion, lastTime, LocalDateTime.now())) {
            persistentService.save(aggregate.createSnapshot());
        }
    }

    public void tryCreateCacheSnapshot(Snapshotable<?> aggregate, Snapshot lastSnapshot) {
        if (cacheService == null) return;
        String aggregateType = aggregate.getClass().getSimpleName();

        SnapshotPolicy policy = policyProvider.getPolicyFor(aggregateType).cache();
        if (!policy.enabled()) return;

        int lastVersion = lastSnapshot == null ? 0 : lastSnapshot.version();
        if (lastVersion == aggregate.getVersion()) return;

        LocalDateTime lastTime = lastSnapshot == null ? null : lastSnapshot.occurredOn();
        if (policy.shouldTrigger(aggregate.getVersion(), lastVersion, lastTime, LocalDateTime.now())) {
            cacheService.save(aggregate.createSnapshot());
        }
    }

    public Snapshot getLatest(String aggregateType, String aggregateId, Class<? extends Snapshot> clazz) {
        SnapshotPolicyConfig policyConfig = policyProvider.getPolicyFor(aggregateType);

        if (policyConfig.cache().enabled() && cacheService != null) {
            Snapshot snapshot = cacheService.get(aggregateType, aggregateId, clazz);
            if (snapshot != null) return snapshot;
        }

        if (policyConfig.persistent().enabled() && persistentService != null) {
            return persistentService.get(aggregateType, aggregateId, clazz);
        }

        return null;
    }

    public Snapshot getByVersion(String aggregateType, String aggregateId, long version, Class<? extends Snapshot> clazz) {
        SnapshotPolicyConfig policyConfig = policyProvider.getPolicyFor(aggregateType);

        if (policyConfig.persistent().enabled() && persistentService != null) {
            return persistentService.get(aggregateType, aggregateId, version, clazz);
        }
        return null;
    }

    public Snapshot getByOccurredTime(String aggregateType, String aggregateId, LocalDateTime occurredOn, Class<? extends Snapshot> clazz) {
        SnapshotPolicyConfig policyConfig = policyProvider.getPolicyFor(aggregateType);

        if (policyConfig.persistent().enabled() && persistentService != null) {
            return persistentService.get(aggregateType, aggregateId, occurredOn, clazz);
        }
        return null;
    }
}
