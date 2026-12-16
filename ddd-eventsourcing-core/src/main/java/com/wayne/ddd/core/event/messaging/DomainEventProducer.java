package com.wayne.ddd.core.event.messaging;

import com.wayne.ddd.core.event.IDomainEvent;

import java.util.Collection;

public interface DomainEventProducer {

    void send(IDomainEvent event);

    default void sendBatch(Collection<IDomainEvent> events) {
        events.forEach(this::send);
    }
}
