package com.wayne.ddd.starter.event.codec;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.DomainEventRegistry;
import com.wayne.ddd.core.event.DomainEventSerializer;
import com.wayne.ddd.core.event.IDomainEvent;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class DefaultEventCodec implements DomainEventCodec {
    private final List<DomainEventRegistry> registries;
    private final List<DomainEventSerializer> serializers;

    public DefaultEventCodec(List<DomainEventRegistry> registries, List<DomainEventSerializer> serializers) {
        this.registries = registries;
        this.serializers = serializers;
    }

    @Override
    public Class<? extends IDomainEvent> getEventClass(String eventType) {
        return findEventClass(eventType);
    }

    @Override
    public String encode(IDomainEvent event) {
        return findSerialize(event.getClass()).serialize(event);
    }

    @Override
    public IDomainEvent decode(String content, String eventType) {
        Class<? extends IDomainEvent> clazz = findEventClass(eventType);
        if (clazz == null) {
            throw new IllegalArgumentException("Unregistered event type: " + eventType);
        }
        return decode(content, clazz);
    }

    @Override
    public IDomainEvent decode(byte[] content, String eventType) {
        return decode(new String(content, StandardCharsets.UTF_8), eventType);
    }

    @Override
    public <T extends IDomainEvent> T decode(String content, Class<T> clazz) {
        return findSerialize(clazz).deserialize(content, clazz);
    }

    private Class<? extends IDomainEvent> findEventClass(String eventType) {
        return registries.stream()
                .map(registry -> registry.getEventClass(eventType))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private DomainEventSerializer findSerialize(Class<? extends IDomainEvent> clazz) {
        return serializers.stream()
                .filter(s -> s.supports(clazz))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No serializer found for " + clazz));
    }
}
