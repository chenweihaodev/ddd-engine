package com.wayne.ddd.starter.event.messaging;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.starter.properties.MessagingProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.MessageBuilder;
import org.apache.rocketmq.client.apis.producer.Producer;

@Slf4j
public class RocketMqDomainEventProducer extends AbstractDomainEventProducer {

    private final Producer producer;

    public RocketMqDomainEventProducer(Producer producer, DomainEventCodec eventCodec, MessagingProperties properties) {
        super(eventCodec, properties);
        this.producer = producer;
    }

    public void send(IDomainEvent event) {
        try {
            MessageBuilder messageBuilder = ClientServiceProvider.loadService().newMessageBuilder()
                    .setTopic(getTopic(event))
                    .setTag(getTag(event.metadata()))
                    .setKeys(event.aggregateId())
                    .setBody(getBody(event));
            if (properties.isEnableFifo()) {
                messageBuilder.setMessageGroup(event.aggregateId());
            }
            producer.send(messageBuilder.build());
        } catch (ClientException e) {
            log.error("Failed to send MQ message for event: {}", event.getClass().getName(), e);
            throw new RuntimeException("MQ send failed", e);
        }

    }
}
