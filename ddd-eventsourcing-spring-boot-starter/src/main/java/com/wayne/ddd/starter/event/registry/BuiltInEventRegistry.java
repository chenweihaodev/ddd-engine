package com.wayne.ddd.starter.event.registry;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.outbox.OutboxExceptionEvent;
import com.wayne.ddd.core.event.DomainEventRegistry;

import java.util.HashMap;
import java.util.Map;

public class BuiltInEventRegistry implements DomainEventRegistry {

    private final Map<String, Class<? extends IDomainEvent>> eventMap = new HashMap<>();

    public BuiltInEventRegistry() {
        register(OutboxExceptionEvent.class);
    }

    private void register(Class<? extends IDomainEvent> clazz) {
        eventMap.put(clazz.getName(), clazz);
        eventMap.put(clazz.getSimpleName(), clazz);

        DomainEvent annotation = clazz.getAnnotation(DomainEvent.class);
        if (annotation != null && !annotation.value().isBlank()) {
            eventMap.put(annotation.value(), clazz);
        }
    }

    @Override
    public Class<? extends IDomainEvent> getEventClass(String eventType) {
        return eventMap.get(eventType);
    }
}
