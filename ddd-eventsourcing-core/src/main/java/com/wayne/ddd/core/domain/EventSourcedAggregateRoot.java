package com.wayne.ddd.core.domain;

import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

import java.util.List;

/**
 * Base class for Event-Sourced aggregate roots.
 * Provides standard mechanisms for state reconstruction and snapshotting.
 *
 * @param <ID> the type of the aggregate root identifier
 */
public abstract class EventSourcedAggregateRoot<ID extends BaseId<?>> extends AggregateRoot<ID> {

    /**
     * Applies a domain event to mutate the aggregate's internal state.
     * <b>IMPORTANT:</b> This method is used for both live event handling and event replay.
     * It MUST NOT call {@link #registerEvent(IDomainEvent)} internally.
     *
     * @param event the domain event to apply
     */
    protected abstract void apply(IDomainEvent event);

    public void replayEvents(List<IDomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        events.forEach(event -> {
            this.apply(event);
            this.setVersion(event.version());
        });
    }

    protected void registerEvent(IDomainEvent event) {
        int nextVersion = this.getVersion() + 1;

        EventMetadata metadata = EventMetadata.of(
                event.getClass().getSimpleName(),
                this.getClass().getSimpleName(),
                this.getId().getValue().toString(),
                nextVersion);

        IDomainEvent enrichedEvent = event.withMetadata(metadata);

        super.registerEvent(enrichedEvent);
        this.apply(enrichedEvent);
        this.setVersion(nextVersion);
    }
}
