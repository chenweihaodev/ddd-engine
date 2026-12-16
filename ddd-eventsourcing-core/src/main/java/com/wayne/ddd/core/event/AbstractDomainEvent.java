package com.wayne.ddd.core.event;

public abstract class AbstractDomainEvent implements IDomainEvent {
    private EventMetadata metadata;

    protected AbstractDomainEvent() {}

    protected AbstractDomainEvent(EventMetadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        this.metadata = metadata;
        return this;
    }
}
