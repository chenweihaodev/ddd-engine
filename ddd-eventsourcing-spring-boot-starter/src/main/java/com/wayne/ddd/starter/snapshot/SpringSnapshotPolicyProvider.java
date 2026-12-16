package com.wayne.ddd.starter.snapshot;

import com.wayne.ddd.core.snapshot.SnapshotPolicyConfig;
import com.wayne.ddd.core.snapshot.SnapshotPolicyProvider;
import com.wayne.ddd.starter.properties.SnapshotProperties;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SpringSnapshotPolicyProvider implements SnapshotPolicyProvider {

    private final SnapshotProperties properties;

    private final Map<String, SnapshotPolicyConfig> configCache = new ConcurrentHashMap<>();

    public SpringSnapshotPolicyProvider(SnapshotProperties properties) {
        this.properties = properties;
    }

    @Override
    public SnapshotPolicyConfig getPolicyFor(String aggregateTypeName) {
        return configCache.computeIfAbsent(aggregateTypeName, properties::getPolicyFor);
    }
}
