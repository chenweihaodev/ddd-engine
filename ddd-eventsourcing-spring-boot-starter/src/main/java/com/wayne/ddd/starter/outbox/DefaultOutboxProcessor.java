package com.wayne.ddd.starter.outbox;


import com.wayne.ddd.core.outbox.OutboxMessage;
import com.wayne.ddd.core.outbox.OutboxProcessor;
import com.wayne.ddd.core.outbox.OutboxService;
import com.wayne.ddd.core.util.PartitionedExecutor;
import com.wayne.ddd.starter.properties.OutboxProperties;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;

@Slf4j
public class DefaultOutboxProcessor implements OutboxProcessor {

    private final OutboxService outboxService;
    private final Semaphore processingSemaphore;
    private final PartitionedExecutor partitionedExecutor;

    public DefaultOutboxProcessor(OutboxService outboxService, OutboxProperties outboxProperties, PartitionedExecutor partitionedExecutor) {
        this.outboxService = outboxService;
        processingSemaphore = new Semaphore(outboxProperties.getBatch().getBatchConcurrency());
        this.partitionedExecutor = partitionedExecutor;
    }

    @Override
    public void processPendingMessages() {
        if (!processingSemaphore.tryAcquire()) {
            log.debug("Maximum concurrent batches reached, skipping this cycle");
            return;
        }
        try {
            List<OutboxMessage> messages = outboxService.fetchPending();
            if (messages.isEmpty()) {
                return;
            }
            log.info("Processing {} pending outbox messages", messages.size());
            processMessageBatch(messages);
        } finally {
            processingSemaphore.release();
        }
    }

    @Override
    public void processRetryableMessages() {
        List<OutboxMessage> messages = outboxService.fetchRetryable();
        if (messages.isEmpty()) {
            return;
        }

        log.info("Processing {} retryable outbox messages", messages.size());
        processMessageBatch(messages);
    }

    /**
     * 清理已处理的消息
     */
    @Override
    public int cleanupProcessedMessages() {
        int deletedCount = outboxService.cleanupProcessed();

        if (deletedCount > 0) {
            log.info("Cleaned up {} processed outbox messages", deletedCount);
        }
        return deletedCount;
    }

    private void processMessageBatch(List<OutboxMessage> messages) {
        List<CompletableFuture<Boolean>> futures = messages.stream()
                .map(this::processMessage)
                .toList();

        // 等待所有消息处理完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // 记录指标
        long successCount = futures.stream()
                .mapToLong(f -> {
                    try {
                        return Boolean.TRUE.equals(f.getNow(false)) ? 1 : 0;
                    } catch (Exception e) {
                        return 0;
                    }
                }).sum();

        log.info("Processed {} outbox messages", successCount);
    }

    private CompletableFuture<Boolean> processMessage(OutboxMessage message) {
        return partitionedExecutor.supplyAsync(new PartitionedExecutor.PartitionedSupplier<>() {

            @Override
            public Boolean get() {
                try {
                    return outboxService.processMessage(message);
                } catch (Exception e) {
                    log.error("Unexpected error processing message with event id: {}", message.getEventId(), e);
                    return false;
                }
            }

            @Override
            public String getPartitionKey() {
                return message.getAggregateId();
            }
        });
    }

}
