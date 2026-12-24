package com.wayne.ddd.core.exception;

import java.util.Collection;
import java.util.List;

public class DuplicateOutboxEventException extends DomainException {
    private final List<String> eventIds;

    public DuplicateOutboxEventException(String eventId, Throwable cause) {
        super("Outbox event already exists: " + eventId, cause);
        this.eventIds = List.of(eventId);
    }

    public DuplicateOutboxEventException(Collection<String> eventIds, Throwable cause) {
        super("Outbox events already exists: " + eventIds, cause);
        this.eventIds = List.copyOf(eventIds);
    }

    public List<String> getEventIds() {
        return eventIds;
    }
}
