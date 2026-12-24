package com.wayne.ddd.core.outbox;

import com.wayne.ddd.core.event.IDomainEvent;

import java.time.LocalDateTime;

public class OutboxMessage {

    private final IDomainEvent payload;

    private OutboxStatus status;

    private int retryCount;

    private String lastError;

    private LocalDateTime nextRetryTime;

    private LocalDateTime processedAt;

    private OutboxMessage(IDomainEvent payload, OutboxStatus status, int retryCount, String lastError, LocalDateTime nextRetryTime, LocalDateTime processedAt) {
        this.payload = payload;
        this.status = status;
        this.retryCount = retryCount;
        this.lastError = lastError;
        this.nextRetryTime = nextRetryTime;
        this.processedAt = processedAt;
    }

    public static OutboxMessage wrap(IDomainEvent event) {
        return new OutboxMessage(
                event,
                OutboxStatus.PENDING,
                0,
                null,
                null,
                null);
    }

    public static OutboxMessage reconstruct(IDomainEvent event, OutboxStatus status, int retryCount, String lastError, LocalDateTime nextRetryTime, LocalDateTime processedAt) {
        return new OutboxMessage(
                event,
                status,
                retryCount,
                lastError,
                nextRetryTime,
                processedAt);
    }

    public void markAsProcessing() {
        this.status = OutboxStatus.PROCESSING;
    }

    public void markAsProcessed() {
        this.status = OutboxStatus.PROCESSED;
        this.nextRetryTime = null;
        this.processedAt = LocalDateTime.now();
    }

    public void markAsFailed(String error, LocalDateTime nextRetryTime) {
        this.status = OutboxStatus.FAILED;
        this.lastError = error;
        this.retryCount++;
        this.nextRetryTime = nextRetryTime;
    }

    public IDomainEvent getPayload() {
        return payload;
    }

    public String getEventId() {
        return this.payload.eventId();
    }

    public String getAggregateId() {
        return this.payload.aggregateId();
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getLastError() {
        return lastError;
    }

    public LocalDateTime getNextRetryTime() {
        return nextRetryTime;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

}
