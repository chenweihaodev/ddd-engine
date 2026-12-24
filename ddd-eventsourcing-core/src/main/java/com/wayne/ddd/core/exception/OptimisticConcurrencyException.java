package com.wayne.ddd.core.exception;

public class OptimisticConcurrencyException extends DomainException {

    private final String aggregateType;
    private final String aggregateId;
    private final Integer expectedVersion;

    public OptimisticConcurrencyException(String aggregateType, String aggregateId, Integer expectedVersion) {
        super(String.format("Optimistic concurrency conflict: aggregateType=%s, aggregateId=%s, expectedVersion=%s",
                aggregateType, aggregateId, expectedVersion));
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.expectedVersion = expectedVersion;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public Integer getExpectedVersion() {
        return expectedVersion;
    }
}
