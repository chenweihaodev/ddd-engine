package com.wayne.ddd.core.domain;

import com.wayne.ddd.core.event.IDomainEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for all aggregate roots in the domain layer.
 * This class focuses solely on the lifecycle of domain events (registration, retrieval, and clearing).
 * For Event-Sourcing specific features, refer to {@link EventSourcedAggregateRoot}.
 *
 * @param <ID> the type of the aggregate root identifier
 */
public abstract class AggregateRoot<ID extends BaseId<?>> implements IAggregateRoot<ID> {

    private transient final List<IDomainEvent> changes = new ArrayList<>();

    private int version = -1;

    /**
     * Retrieves the unique identifier of this aggregate.
     *
     * @return the aggregate identifier
     */
    public abstract ID getId();

    /**
     * Gets the current version of the aggregate.
     * Used primarily for optimistic concurrency control and event sourcing.
     *
     * @return the current version, starting from -1 for a new aggregate.
     */
    public int getVersion() {
        return version;
    }

    /**
     * Sets the version. Intended for use by the framework during event replay or initialization.
     *
     * @param version the new version
     */
    protected void setVersion(int version) {
        this.version = version;
    }

    /**
     * Registers a new domain event to be published upon successful transaction commit.
     *
     * @param event the domain event to register
     */
    protected void registerEvent(IDomainEvent event) {
        this.changes.add(event);
    }

    /**
     * Retrieves the list of uncommitted domain events.
     *
     * @return an immutable list of uncommitted events
     */
    public List<IDomainEvent> getUncommittedEvents() {
        return Collections.unmodifiableList(changes);
    }

    /**
     * Clears the uncommitted domain events.
     * Typically called by the repository after events are successfully persisted.
     */
    public void markChangesAsCommitted() {
        this.changes.clear();
    }

}
