package com.wayne.ddd.core.event;

public interface DomainEventRegistry {

    Class<? extends IDomainEvent> getEventClass(String eventType);

}
