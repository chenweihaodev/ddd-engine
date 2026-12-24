package com.wayne.ddd.starter.properties;

import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.outbox.DuplicateOutboxStrategy;
import com.wayne.ddd.core.outbox.OutboxExceptionEvent;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "ddd.event.outbox")
public class OutboxProperties {

    /**
     * 开启发件箱
     */
    private boolean enabled = false;

    /**
     * 发件箱重复策略
     */
    private DuplicateOutboxStrategy duplicateStrategy = DuplicateOutboxStrategy.IGNORE;

    /**
     * 批处理/清理
     */
    private Batch batch = new Batch();

    /**
     * 重试
     */
    private Retry retry = new Retry();

    /**
     * 调度
     */
    private Scheduler scheduler = new Scheduler();

    @Data
    public static class Batch {
        private boolean saveBatch = false;  // 批量存储
        private int batchSize = 50;         // 批量处理大小
        private int batchConcurrency = 3;   // 允许同时运行的批量数量（Semaphore）
        private int partitionCount = 5;     // 分区线程池大小
        private int retentionDays = 90;     // 清理保留天数
    }

    @Data
    public static class Retry {
        private int maxAttempts = 3;        // 最大执行次数
        private int alertThreshold = 3;     // 异常事件阈值
        private Class<? extends IDomainEvent> alertEventClass = OutboxExceptionEvent.class; // 异常事件类型

        // 默认指数退避参数
        private Duration initialDelay = Duration.ofMinutes(2);
        private Duration maxDelay = Duration.ofMinutes(64);
        private int maxExponent = 6;
    }

    @Data
    public static class Scheduler {
        private boolean schedulingEnabled = false;  // 开启定时
        private long pendingDelay = 1000;           // 等待处理间隔
        private long retryDelay = 5000;             // 重试处理间隔
        private String cleanCron = "0 0 2 * * ?";   // 清理频率
    }

}
