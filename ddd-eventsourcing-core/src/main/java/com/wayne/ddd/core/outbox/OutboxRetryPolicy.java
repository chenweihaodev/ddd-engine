package com.wayne.ddd.core.outbox;

import java.time.Duration;

public interface OutboxRetryPolicy {

    /**
     * Calculate the next retry delay based on the number of retries.
     * @param retryCount Number of Failures
     */
    Duration nextDelay(int retryCount);
}
