package com.wayne.ddd.core.snapshot;

public interface SnapshotPolicyProvider {

    SnapshotPolicyConfig getPolicyFor(String aggregateTypeName);
}
