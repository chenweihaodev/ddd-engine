package com.wayne.ddd.core.outbox;

public interface OutboxProcessor {

    void processPendingMessages();

    void processRetryableMessages();

    int cleanupProcessedMessages();
}
