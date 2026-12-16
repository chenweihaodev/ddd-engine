package com.wayne.ddd.starter.properties;

import com.wayne.ddd.core.snapshot.SnapshotPolicyConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "ddd.snapshot")
@Data
public class SnapshotProperties {

    private SnapshotPolicyConfig defaultPolicy = SnapshotPolicyConfig.defaultConfig();

    private Map<String, SnapshotPolicyConfig> aggregatePolicies = new HashMap<>();

    public SnapshotPolicyConfig getPolicyFor(String aggregateTypeName) {
        SnapshotPolicyConfig local = aggregatePolicies.get(aggregateTypeName.toLowerCase());
        SnapshotPolicyConfig global = SnapshotPolicyConfig.defaultConfig();

        if (local == null) {
            return new SnapshotPolicyConfig(
                    global.cache().merge(defaultPolicy.cache()),
                    global.persistent().merge(defaultPolicy.persistent()));
        }

        return new SnapshotPolicyConfig(
                global.cache().merge(defaultPolicy.cache()).merge(local.cache()),
                global.persistent().merge(defaultPolicy.persistent()).merge(local.persistent()));
    }

}
