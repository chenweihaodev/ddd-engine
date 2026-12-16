package com.wayne.ddd.core.event.messaging;

public interface DomainEventConsumer {

    void handle(byte[] content, String eventType);
}
