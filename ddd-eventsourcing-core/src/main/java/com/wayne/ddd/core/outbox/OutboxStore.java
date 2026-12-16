package com.wayne.ddd.core.outbox;

import java.time.LocalDateTime;
import java.util.List;

public interface OutboxStore {

    void save(OutboxMessage message);

    void saveBatch(List<OutboxMessage> messages);

    boolean updateStatus(OutboxMessage message, OutboxStatus expectedStatus);

    List<OutboxMessage> findPending(int limit);

    List<OutboxMessage> findRetryable(int limit, int retryCount, LocalDateTime now);

    int deleteProcessedBefore(LocalDateTime time);

}
