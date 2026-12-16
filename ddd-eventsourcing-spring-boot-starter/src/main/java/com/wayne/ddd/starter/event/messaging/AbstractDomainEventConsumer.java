package com.wayne.ddd.starter.event.messaging;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.messaging.DomainEventConsumer;
import com.wayne.ddd.core.event.messaging.InboundEventTransformer;
import com.wayne.ddd.core.event.messaging.RemoteEvent;
import com.wayne.ddd.core.util.StringFormat;
import com.wayne.ddd.starter.properties.MessagingProperties;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

public abstract class AbstractDomainEventConsumer implements DomainEventConsumer {

    private final DomainEventPublisher eventPublisher;
    private final DomainEventCodec eventCodec;
    private final List<InboundEventTransformer> transformers;
    private final MessagingProperties properties;

    public AbstractDomainEventConsumer(DomainEventPublisher eventPublisher, DomainEventCodec eventCodec, List<InboundEventTransformer> transformers, MessagingProperties properties) {
        this.eventPublisher = eventPublisher;
        this.eventCodec = eventCodec;
        this.transformers = transformers;
        this.properties = properties;
    }

    @Override
    public void handle(byte[] bytes, String eventType) {
        IDomainEvent domainEvent = transferToInternalEventIfNecessary(eventCodec.decode(bytes, eventType));
        eventPublisher.publish(RemoteEvent.of(domainEvent));
    }

    protected EventMetadata getEventMetadata(String tag) {
        Map<String, String> map = StringFormat.parse(properties.getTagFormat(), tag);
        return EventMetadata.of(map.get("eventId"), map.get("eventType"), map.get("aggregateType"), map.get("aggregateId"), Integer.parseInt(map.getOrDefault("version", "0")));
    }

    private IDomainEvent transferToInternalEventIfNecessary(IDomainEvent event) {
        if (CollectionUtils.isEmpty(transformers)) return event;

        return transformers.stream()
                .filter(t -> t.supports(event))
                .map(t -> t.transform(event))
                .findAny().orElse(event);
    }
}
