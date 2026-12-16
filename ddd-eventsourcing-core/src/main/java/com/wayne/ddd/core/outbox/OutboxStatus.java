package com.wayne.ddd.core.outbox;

public enum OutboxStatus {
    PENDING,

    PROCESSING,

    PROCESSED,

    FAILED;
}
