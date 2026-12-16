package com.wayne.ddd.starter.event.messaging;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.messaging.InboundEventTransformer;
import com.wayne.ddd.starter.properties.MessagingProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
public class RocketMqDomainEventConsumer extends AbstractDomainEventConsumer implements RocketMQListener {

    public RocketMqDomainEventConsumer(DomainEventPublisher eventPublisher, DomainEventCodec eventCodec, List<InboundEventTransformer> transformers, MessagingProperties messagingProperties) {
        super(eventPublisher, eventCodec, transformers, messagingProperties);
    }

    @Override
    public ConsumeResult consume(MessageView messageView) {
        byte[] bytes = new byte[messageView.getBody().remaining()];
        messageView.getBody().get(bytes);
        String tag = messageView.getTag().orElse(null);

        try {
            handle(bytes, getEventMetadata(tag).eventType());
            return ConsumeResult.SUCCESS;
        } catch (Exception e) {
            log.error("Failed to consume MQ message. MsgId: {}, Topic: {}, Tag: {}, Body: {}",
                    messageView.getMessageId(), messageView.getTopic(), tag, new String(bytes, StandardCharsets.UTF_8), e);
            throw new RuntimeException("MQ consume failed", e);
        }
    }

}
