package com.wayne.ddd.starter.snapshot;

import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.SnapshotPolicy;
import com.wayne.ddd.core.snapshot.SnapshotSerializer;
import com.wayne.ddd.core.snapshot.SnapshotStore;
import com.wayne.ddd.starter.properties.SnapshotProperties;
import org.springframework.data.redis.core.RedisTemplate;

import java.text.MessageFormat;
import java.time.Duration;

public class RedisSnapshotStore implements SnapshotStore {

    private final String SNAPSHOT_DATA_REDIS_KEY_PATTERN = "{0}_snapshot_data:{1}";

    private final RedisTemplate<String, Object> redisTemplate;
    private final SnapshotSerializer serializer;
    private final SnapshotProperties properties;

    public RedisSnapshotStore(RedisTemplate<String, Object> redisTemplate, SnapshotSerializer serializer, SnapshotProperties properties) {
        this.redisTemplate = redisTemplate;
        this.serializer = serializer;
        this.properties = properties;
    }

    @Override
    public void save(Snapshot snapshot) {
        // 保存快照数据 Key = {aggregateType}_snapshot_data:{aggregateId}
        String key = MessageFormat.format(SNAPSHOT_DATA_REDIS_KEY_PATTERN, camelCaseToSnakeCase(snapshot.aggregateType()), snapshot.aggregateId());

        SnapshotPolicy redisPolicy = properties.getPolicyFor(snapshot.aggregateType()).cache();
        Duration ttl = redisPolicy.retentionPeriod();

        if (ttl != null && !ttl.isZero() && !ttl.isNegative()) {
            redisTemplate.opsForValue().set(key, serializer.serialize(snapshot), ttl);
        } else {
            redisTemplate.opsForValue().set(key, serializer.serialize(snapshot));
        }

    }

    @Override
    public <T extends Snapshot> T get(String aggregateType, String aggregateId, Class<T> clazz) {
        String key = MessageFormat.format(SNAPSHOT_DATA_REDIS_KEY_PATTERN, camelCaseToSnakeCase(aggregateType), aggregateId);
        Object data = redisTemplate.opsForValue().get(key);
        return data != null ? serializer.deserialize(data.toString(), clazz) : null;
    }

    private String camelCaseToSnakeCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }
        return camelCase.replaceAll("[A-Z]", "_$0").toLowerCase().replaceFirst("_", "");
    }
}
