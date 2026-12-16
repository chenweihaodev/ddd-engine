package com.wayne.ddd.core.event;

import java.util.Collection;

public interface DomainEventPublisher {

    void publish(IDomainEvent event);

    void publishAll(Collection<IDomainEvent> events);

    EventDeliveryType getDeliveryType();

}
