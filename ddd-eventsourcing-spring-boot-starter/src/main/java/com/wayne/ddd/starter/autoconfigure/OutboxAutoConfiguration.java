package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.outbox.OutboxProcessor;
import com.wayne.ddd.core.outbox.OutboxRetryPolicy;
import com.wayne.ddd.core.outbox.OutboxService;
import com.wayne.ddd.core.outbox.OutboxStore;
import com.wayne.ddd.core.util.PartitionedExecutor;
import com.wayne.ddd.starter.event.publisher.EventPublisherRouter;
import com.wayne.ddd.starter.outbox.DefaultMybatisOutboxStore;
import com.wayne.ddd.starter.outbox.DefaultOutboxProcessor;
import com.wayne.ddd.starter.outbox.DefaultOutboxService;
import com.wayne.ddd.starter.outbox.ExponentialBackoffRetryPolicy;
import com.wayne.ddd.starter.outbox.po.OutboxRecordMapper;
import com.wayne.ddd.starter.properties.OutboxProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@AutoConfiguration
@EnableConfigurationProperties(OutboxProperties.class)
@ConditionalOnProperty(prefix = "ddd.event.outbox", name = "enabled", havingValue = "true")
@AutoConfigureAfter({EventRegistryAutoConfiguration.class, EventCodecAutoConfiguration.class})
public class OutboxAutoConfiguration {

    @Bean(destroyMethod = "shutdown")
    public PartitionedExecutor outboxPartitionedExecutor(OutboxProperties properties) {
        return new PartitionedExecutor(properties.getBatch().getPartitionCount(), "outbox-partition");
    }

    @Bean
    @ConditionalOnMissingBean
    public OutboxRetryPolicy outboxRetryPolicy(OutboxProperties properties) {
        return new ExponentialBackoffRetryPolicy(
                properties.getRetry().getInitialDelay().toMinutes(),
                properties.getRetry().getMaxDelay().toMinutes(),
                properties.getRetry().getMaxExponent());
    }

    @ConditionalOnClass(name = "com.baomidou.mybatisplus.core.mapper.BaseMapper")
    @MapperScan(basePackageClasses = OutboxRecordMapper.class)
    public static class OutboxMybatisAutoConfiguration {

        @Bean
        public OutboxStore outboxStore(DomainEventCodec eventCodec) {
            return new DefaultMybatisOutboxStore(eventCodec);
        }
    }

    @Bean
    public OutboxService outboxService(OutboxStore outboxStore, OutboxProperties outboxProperties, EventPublisherRouter eventPublisherRouter, DomainEventCodec eventCodec, OutboxRetryPolicy retryPolicy) {
        return new DefaultOutboxService(outboxStore, outboxProperties, eventPublisherRouter, eventCodec, retryPolicy);
    }

    @Bean
    public OutboxProcessor outboxProcessor(OutboxService outboxService, OutboxProperties outboxProperties, PartitionedExecutor partitionedExecutor) {
        return new DefaultOutboxProcessor(outboxService, outboxProperties, partitionedExecutor);
    }

    @ConditionalOnProperty(prefix = "ddd.event.outbox.scheduler", name = "scheduling-enabled", havingValue = "true")
    @EnableScheduling
    public static class OutboxSchedulingAutoConfiguration {

        @Bean
        public OutboxScheduler outboxScheduler(OutboxProcessor processor) {
            return new OutboxScheduler(processor);
        }

        public static class OutboxScheduler {

            private final OutboxProcessor processor;

            public OutboxScheduler(OutboxProcessor processor) {
                this.processor = processor;
            }

            @Scheduled(fixedDelayString = "${ddd.event.outbox.scheduler.pending-delay:1000}")
            public void processPending() {
                processor.processPendingMessages();
            }

            @Scheduled(fixedDelayString = "${ddd.event.outbox.scheduler.retry-delay:5000}")
            public void processRetryable() {
                processor.processRetryableMessages();
            }

            @Scheduled(cron = "${ddd.event.outbox.scheduler.clean-cron:0 0 2 * * ?}")
            public void cleanup() {
                processor.cleanupProcessedMessages();
            }
        }
    }
}
