package com.wayne.ddd.core.event.messaging;

import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

public class RemoteEvent implements IDomainEvent {

    private final IDomainEvent original;

    public RemoteEvent(IDomainEvent event) {
        this.original = event;
    }

    public static RemoteEvent of(IDomainEvent event) {
        return new RemoteEvent(event);
    }

    public IDomainEvent getOriginal() {
        return original;
    }

    @Override
    public EventMetadata metadata() {
        return original.metadata();
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        throw new UnsupportedOperationException("This remote event does not support operate metadata.");
    }
}
