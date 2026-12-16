package com.wayne.ddd.starter.event.messaging;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.messaging.DomainEventProducer;
import com.wayne.ddd.core.util.StringFormat;
import com.wayne.ddd.starter.properties.MessagingProperties;
import org.apache.rocketmq.shaded.io.opentelemetry.api.internal.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public abstract class AbstractDomainEventProducer implements DomainEventProducer {

    protected final DomainEventCodec eventCodec;
    protected final MessagingProperties properties;

    public AbstractDomainEventProducer(DomainEventCodec eventCodec, MessagingProperties properties) {
        this.eventCodec = eventCodec;
        this.properties = properties;
    }

    protected String getTopic(IDomainEvent event) {
        return StringUtils.isNullOrEmpty(properties.getDefaultTopic()) ?
                event.aggregateType() :
                properties.getDefaultTopic();
    }

    protected String getTag(EventMetadata metadata) {
        String tagFormat = properties.getTagFormat();
        if (tagFormat == null || tagFormat.isBlank()) return tagFormat;

        return StringFormat.format(tagFormat, Map.of(
                "eventId", metadata.eventId(),
                "eventType", metadata.eventType(),
                "aggregateType",metadata.aggregateType(),
                "aggregateId", metadata.aggregateId(),
                "version", String.valueOf(metadata.version())));
    }

    protected byte[] getBody(IDomainEvent event) {
        return eventCodec.encode(event).getBytes(StandardCharsets.UTF_8);
    }

}
