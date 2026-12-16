package com.wayne.ddd.core.exception;

public class OptimisticConcurrencyException extends DomainException {

    public OptimisticConcurrencyException() {
        super("Optimistic concurrency exception");
    }

    public OptimisticConcurrencyException(String message) {
        super(message);
    }
}
