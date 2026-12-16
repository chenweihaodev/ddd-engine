package com.wayne.ddd.core.outbox;

import java.util.List;

public interface OutboxService {

    List<OutboxMessage> fetchPending();

    List<OutboxMessage> fetchRetryable();

    int cleanupProcessed();

    void record(OutboxMessage event);

    void recordAll(List<OutboxMessage> events);

    boolean processMessage(OutboxMessage message);
}
