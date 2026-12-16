package com.wayne.ddd.core.event;

import java.time.LocalDateTime;

public interface IDomainEvent {

    EventMetadata metadata();

    IDomainEvent withMetadata(EventMetadata metadata);

    default String eventId() {
        return metadata().eventId();
    }

    default String eventType() {
        return metadata().eventType();
    }

    default LocalDateTime occurredOn() {
        return metadata().occurredOn();
    }

    default String aggregateType() {
        return metadata().aggregateType();
    }

    default String aggregateId() {
        return metadata().aggregateId();
    }

    default int version() {
        return metadata().version();
    }


}
