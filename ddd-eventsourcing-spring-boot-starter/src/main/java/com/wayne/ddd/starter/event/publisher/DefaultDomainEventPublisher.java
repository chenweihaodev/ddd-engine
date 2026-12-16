package com.wayne.ddd.starter.event.publisher;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.messaging.RemoteEvent;
import com.wayne.ddd.core.outbox.OutboxMessage;
import com.wayne.ddd.core.outbox.OutboxService;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DefaultDomainEventPublisher implements DomainEventPublisher {

    private final EventPublisherRouter router;
    private final OutboxService outboxService;

    private final Map<Class<?>, Boolean> outboxCache = new ConcurrentHashMap<>();

    public DefaultDomainEventPublisher(EventPublisherRouter eventPublisherRouter, OutboxService outboxService) {
        this.router = eventPublisherRouter;
        this.outboxService = outboxService;
    }

    public void publish(IDomainEvent event) {
        if (isUseOutbox(event)) {
            outboxService.record(OutboxMessage.wrap(event));
            return;
        }

        IDomainEvent originalEvent = event instanceof RemoteEvent remoteEvent ? remoteEvent.getOriginal() : event;
        router.route(event).forEach(publisher -> publisher.publish(originalEvent));
    }

    public void publishAll(Collection<IDomainEvent> events) {
        if (CollectionUtils.isEmpty(events)) return;

        List<IDomainEvent> eventsToRoute = new ArrayList<>();
        List<OutboxMessage> eventsToOutbox = new ArrayList<>();
        for (IDomainEvent event : events) {
            if (isUseOutbox(event)) {
                eventsToOutbox.add(OutboxMessage.wrap(event));
            } else {
                eventsToRoute.add(event);
            }
        }

        if (!eventsToOutbox.isEmpty()) {
            outboxService.recordAll(eventsToOutbox);
        }

        if (eventsToRoute.isEmpty()) return;

        // 路由并分组
        Map<DomainEventPublisher, List<IDomainEvent>> grouped = eventsToRoute.stream()
                .flatMap(event -> router.route(event).stream()
                        .map(publisher -> new AbstractMap.SimpleEntry<>(publisher, event instanceof RemoteEvent remoteEvent ? remoteEvent.getOriginal() : event)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        LinkedHashMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));

        // 按组发布事件，先执行Local再执行Remote，二阶提交思路
        grouped.entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> entry.getKey().getDeliveryType() == EventDeliveryType.LOCAL ? 0 : 1))
                .forEach(entry -> entry.getKey().publishAll(entry.getValue()));
    }

    private boolean isUseOutbox(IDomainEvent event) {
        Class<? extends IDomainEvent> eventClass = event instanceof RemoteEvent remoteEvent ? remoteEvent.getOriginal().getClass() : event.getClass();
        return outboxCache.computeIfAbsent(eventClass, clazz -> {
            DomainEvent annotation = clazz.getAnnotation(DomainEvent.class);
            return annotation != null && annotation.useOutbox();
        });
    }

    @Override
    public EventDeliveryType getDeliveryType() {
        throw new UnsupportedOperationException("DefaultDomainEventPublisher is a facade");
    }
}
