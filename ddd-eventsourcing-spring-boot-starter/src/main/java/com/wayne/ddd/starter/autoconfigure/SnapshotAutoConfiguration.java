package com.wayne.ddd.starter.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wayne.ddd.core.snapshot.SnapshotPolicyProvider;
import com.wayne.ddd.core.snapshot.SnapshotSerializer;
import com.wayne.ddd.core.snapshot.SnapshotStore;
import com.wayne.ddd.starter.properties.SnapshotProperties;
import com.wayne.ddd.starter.snapshot.*;
import com.wayne.ddd.starter.snapshot.annotation.CacheSnapshot;
import com.wayne.ddd.starter.snapshot.annotation.PersistentSnapshot;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;

@AutoConfiguration
@EnableConfigurationProperties(SnapshotProperties.class)
public class SnapshotAutoConfiguration {

    @Bean
    public SnapshotPolicyProvider springSnapshotPolicyProvider(SnapshotProperties properties) {
        return new SpringSnapshotPolicyProvider(properties);
    }

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    @ConditionalOnClass(name = "com.fasterxml.jackson.databind.ObjectMapper")
    public SnapshotSerializer jacksonSnapshotSerializer(ObjectMapper dddObjectMapper) {
        return new JacksonSnapshotSerializer(dddObjectMapper);
    }

    @ConditionalOnClass(name = "org.springframework.data.redis.core.RedisTemplate")
    public static class RedisConfiguration {

        @Bean
        @CacheSnapshot
        @ConditionalOnMissingBean(annotation = CacheSnapshot.class)
        public SnapshotStore redisSnapshotStore(RedisTemplate<String, Object> dddRedisTemplate, SnapshotSerializer serializer, SnapshotProperties properties) {
            return new RedisSnapshotStore(dddRedisTemplate, serializer, properties);
        }
    }

    @ConditionalOnClass(name = "com.baomidou.mybatisplus.core.mapper.BaseMapper")
    @MapperScan(basePackageClasses = SnapshotManager.class)
    public static class OutboxMybatisAutoConfiguration {

        @Bean
        @PersistentSnapshot
        @ConditionalOnMissingBean(annotation = PersistentSnapshot.class)
        public SnapshotStore persistentSnapshotStore(SnapshotSerializer snapshotSerializer) {
            return new DefaultMybatisSnapshotStore(snapshotSerializer);
        }
    }

    @Bean
    public SnapshotManager snapshotManager(@CacheSnapshot ObjectProvider<SnapshotStore> cacheProvider,
                                           @PersistentSnapshot ObjectProvider<SnapshotStore> persistentProvider,
                                           SnapshotPolicyProvider policyProvider) {

        SnapshotStore cacheStore = cacheProvider.getIfAvailable();
        SnapshotStore persistentStore = persistentProvider.getIfAvailable();

        if (cacheStore == null && persistentStore == null) {
            throw new IllegalStateException("At least one snapshot storage (Cache or Persistent) must be configured.");
        }

        return new SnapshotManager(cacheStore, persistentStore, policyProvider);
    }
}
