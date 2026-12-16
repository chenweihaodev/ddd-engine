package com.wayne.ddd.starter.event.publisher;

import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.messaging.DomainEventProducer;
import com.wayne.ddd.core.event.messaging.OutboundEventTransformer;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class RemoteDomainEventPublisher implements DomainEventPublisher {

    private final DomainEventProducer domainEventProducer;
    private final List<OutboundEventTransformer> transformers;

    public RemoteDomainEventPublisher(DomainEventProducer domainEventProducer, List<OutboundEventTransformer> transformers) {
        this.domainEventProducer = domainEventProducer;
        this.transformers = transformers != null ? transformers : Collections.emptyList();
    }

    @Override
    public void publish(IDomainEvent event) {
        domainEventProducer.sendBatch(transferToContractsIfNecessary(event));
    }

    @Override
    public void publishAll(Collection<IDomainEvent> events) {
        if (CollectionUtils.isEmpty(events)) return;
        List<IDomainEvent> contracts = events.stream().flatMap(event -> transferToContractsIfNecessary(event).stream()).toList();
        domainEventProducer.sendBatch(contracts);
    }

    @Override
    public EventDeliveryType getDeliveryType() {
        return EventDeliveryType.REMOTE;
    }

    private List<IDomainEvent> transferToContractsIfNecessary(IDomainEvent event) {
        List<IDomainEvent> contracts = transformers.stream()
                .filter(t -> t.supports(event))
                .map(t -> t.transform(event))
                .collect(Collectors.toList());
        if (contracts.isEmpty()) {
            contracts.add(event);
        }
        return contracts;
    }

}
