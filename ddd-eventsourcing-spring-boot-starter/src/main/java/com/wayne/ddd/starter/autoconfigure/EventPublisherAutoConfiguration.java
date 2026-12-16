package com.wayne.ddd.starter.autoconfigure;

import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.messaging.DomainEventProducer;
import com.wayne.ddd.core.event.messaging.OutboundEventTransformer;
import com.wayne.ddd.core.outbox.OutboxService;
import com.wayne.ddd.starter.event.publisher.DefaultDomainEventPublisher;
import com.wayne.ddd.starter.event.publisher.EventPublisherRouter;
import com.wayne.ddd.starter.event.publisher.LocalDomainEventPublisher;
import com.wayne.ddd.starter.event.publisher.RemoteDomainEventPublisher;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.List;

@AutoConfiguration
@AutoConfigureAfter({RocketMQAutoConfiguration.class})
public class EventPublisherAutoConfiguration {

    @Bean
    public LocalDomainEventPublisher localDomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        return new LocalDomainEventPublisher(eventPublisher);
    }

    @Bean
    @ConditionalOnBean(DomainEventProducer.class)
    public RemoteDomainEventPublisher remoteDomainEventPublisher(DomainEventProducer domainEventProducer, List<OutboundEventTransformer> transformers) {
        return new RemoteDomainEventPublisher(domainEventProducer, transformers);
    }

    @Bean
    public EventPublisherRouter eventPublisherRouter(LocalDomainEventPublisher localDomainEventPublisher, @Autowired(required = false) RemoteDomainEventPublisher remoteDomainEventPublisher) {
        return new EventPublisherRouter(localDomainEventPublisher, remoteDomainEventPublisher);
    }

    @Bean
    @Primary
    public DomainEventPublisher domainEventPublisher(EventPublisherRouter eventPublisherRouter, ObjectProvider<OutboxService> outboxServiceProvider) {
        return new DefaultDomainEventPublisher(eventPublisherRouter, outboxServiceProvider.getIfAvailable());
    }
}
