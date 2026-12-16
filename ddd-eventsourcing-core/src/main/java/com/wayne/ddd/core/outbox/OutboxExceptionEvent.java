package com.wayne.ddd.core.outbox;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

@DomainEvent(useOutbox = false, deliveryTypes = EventDeliveryType.LOCAL)
public record OutboxExceptionEvent(
        EventMetadata metadata,
        String errorMessage,
        String originalEventId,
        String originalEventType,
        int retryCount
) implements IDomainEvent, AlertableEvent {

    public static OutboxExceptionEvent of(EventMetadata metadata, String errorMessage, String originalEventId, String originalEventType, int retryCount) {
        return new OutboxExceptionEvent(
                metadata,
                errorMessage,
                originalEventId,
                originalEventType,
                retryCount
        );
    }

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        return new OutboxExceptionEvent(metadata, errorMessage, originalEventId, originalEventType, retryCount);
    }
}
