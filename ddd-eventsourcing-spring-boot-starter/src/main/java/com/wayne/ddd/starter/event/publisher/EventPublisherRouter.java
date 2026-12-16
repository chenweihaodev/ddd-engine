package com.wayne.ddd.starter.event.publisher;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.messaging.RemoteEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EventPublisherRouter {

    private final Map<EventDeliveryType, DomainEventPublisher> publishers = new HashMap<>();
    private final Map<Class<?>, EventDeliveryType[]> deliveryTypeCache = new ConcurrentHashMap<>();

    public EventPublisherRouter(LocalDomainEventPublisher localDomainEventPublisher, RemoteDomainEventPublisher remoteDomainEventPublisher) {
        publishers.put(EventDeliveryType.LOCAL, localDomainEventPublisher);
        if (remoteDomainEventPublisher != null) {
            publishers.put(EventDeliveryType.REMOTE, remoteDomainEventPublisher);
        }
    }

    public List<DomainEventPublisher> route(IDomainEvent event) {
        Class<? extends IDomainEvent> eventClass = event instanceof RemoteEvent remoteEvent ? remoteEvent.getOriginal().getClass() : event.getClass();
        EventDeliveryType[] types = deliveryTypeCache.computeIfAbsent(eventClass, clazz -> {
            DomainEvent annotation = clazz.getAnnotation(DomainEvent.class);
            return annotation != null ? annotation.deliveryTypes() : new EventDeliveryType[] {EventDeliveryType.LOCAL};
        });
        return Arrays.stream(types)
                .filter(type -> !(event instanceof RemoteEvent && type == EventDeliveryType.REMOTE))
                .sorted(Comparator.comparingInt(type -> type == EventDeliveryType.LOCAL ? 0 : 1))
                .map(publishers::get)
                .filter(Objects::nonNull)
                .toList();
    }
}
