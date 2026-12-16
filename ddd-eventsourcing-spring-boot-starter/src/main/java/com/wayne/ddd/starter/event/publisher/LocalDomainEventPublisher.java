package com.wayne.ddd.starter.event.publisher;

import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.DomainEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.util.CollectionUtils;

import java.util.Collection;

public class LocalDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public LocalDomainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(IDomainEvent event) {
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publishAll(Collection<IDomainEvent> events) {
        if (CollectionUtils.isEmpty(events)) return;
        events.forEach(this::publish);
    }

    @Override
    public EventDeliveryType getDeliveryType() {
        return EventDeliveryType.LOCAL;
    }

}
