package com.wayne.ddd.core.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Metadata of a domain event, containing infrastructure-level attributes.
 * Designed as an immutable value object to guarantee thread-safety and event consistency.
 *
 * @param eventId       Unique identifier of the event, primarily used for idempotency and deduplication.
 * @param eventType     The type of the event.
 * @param aggregateType The type of the aggregate root, used for event replay/routing.
 * @param aggregateId   The unique identifier of the aggregate root that emitted this event.
 * @param version       The expected version of the aggregate after this event is applied. Used for optimistic concurrency control.
 * @param occurredOn    The exact timestamp when the event was generated.
 */
public record EventMetadata(
        String eventId,
        String eventType,
        String aggregateType,
        String aggregateId,
        int version,
        LocalDateTime occurredOn
) {
    public static EventMetadata of(String eventType, String aggregateType, String aggregateId, int version) {
        return new EventMetadata(
                UUID.randomUUID().toString(),
                eventType,
                aggregateType,
                aggregateId,
                version,
                LocalDateTime.now()
        );
    }

    public static EventMetadata of(String eventId, String eventType, String aggregateType, String aggregateId, int version) {
        return new EventMetadata(
                eventId,
                eventType,
                aggregateType,
                aggregateId,
                version,
                LocalDateTime.now()
        );
    }
}
