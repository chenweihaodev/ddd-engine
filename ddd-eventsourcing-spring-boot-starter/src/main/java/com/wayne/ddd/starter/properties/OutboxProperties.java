package com.wayne.ddd.starter.properties;

import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.outbox.OutboxExceptionEvent;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ddd.event.outbox")
public class OutboxProperties {

    /**
     * 开启发件箱
     */
    private boolean enabled = false;

    /**
     * 批量存储
     */
    private boolean saveBatch = false;

    /**
     * 分区线程池大小
     */
    private int partitionCount = 5;

    /**
     * 批量处理大小
     */
    private int batchSize = 50;

    /**
     * 允许同时运行的批量数量（Semaphore）
     */
    private int batchConcurrency = 3;

    /**
     * 最大执行次数
     */
    private int maxAttempts = 3;

    /**
     * 清理保留天数
     */
    private int retentionDays = 90;

    /**
     * 开启定时
     */
    private boolean schedulingEnabled = false;
    /**
     * 等待处理间隔
     */
    private long pendingDelay = 1000;
    /**
     * 重试处理间隔
     */
    private long retryDelay = 5000;
    /**
     * 清理频率
     */
    private String cleanCron = "0 0 2 * * ?";

    /**
     * 异常事件阈值
     */
    private int alertThreshold = 3;
    /**
     * 异常事件类型
     */
    private Class<? extends IDomainEvent> alertEventClass = OutboxExceptionEvent.class;

}
