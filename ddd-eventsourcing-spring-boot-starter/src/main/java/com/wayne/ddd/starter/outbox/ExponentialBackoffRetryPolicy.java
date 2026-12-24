package com.wayne.ddd.starter.outbox;

import com.wayne.ddd.core.outbox.OutboxRetryPolicy;

import java.time.Duration;

public class ExponentialBackoffRetryPolicy implements OutboxRetryPolicy {
    private final long initialDelayMinutes;
    private final long maxDelayMinutes;
    private final int maxExponent;

    public ExponentialBackoffRetryPolicy(long initialDelayMinutes,
                                         long maxDelayMinutes,
                                         int maxExponent) {
        this.initialDelayMinutes = initialDelayMinutes;
        this.maxDelayMinutes = maxDelayMinutes;
        this.maxExponent = maxExponent;
    }

    @Override
    public Duration nextDelay(int retryCount) {
        long exp = Math.min(retryCount, maxExponent);
        long minutes = Math.min(initialDelayMinutes * (1L << exp), maxDelayMinutes);
        return Duration.ofMinutes(minutes);
    }
}
