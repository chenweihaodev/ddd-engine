package com.wayne.ddd.starter.reposiroty;

import com.wayne.ddd.core.domain.BaseId;
import com.wayne.ddd.core.domain.EventSourcedAggregateRoot;
import com.wayne.ddd.core.event.DomainEventPublisher;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.repository.EventStore;
import com.wayne.ddd.core.repository.ITemporalRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

/**
 * Abstract base repository for Event-Sourced aggregates.
 * Handles the boilerplate logic of saving events, retrieving snapshots,
 * replaying events, and managing snapshot thresholds.
 *
 * @param <T>  the aggregate type
 * @param <ID> the aggregate identifier type
 */
public abstract class AbstractEventSourcedRepository<T extends EventSourcedAggregateRoot<ID>, ID extends BaseId<?>> implements ITemporalRepository<T, ID> {

    protected final EventStore eventStore;
    private final DomainEventPublisher eventPublisher;
    protected final Class<T> aggregateType;
    protected final Supplier<T> aggregateFactory;

    public AbstractEventSourcedRepository(EventStore eventStore,
                                          DomainEventPublisher eventPublisher,
                                          Class<T> aggregateType,
                                          Supplier<T> aggregateFactory
    ) {
        this.eventStore = eventStore;
        this.eventPublisher = eventPublisher;
        this.aggregateType = aggregateType;
        this.aggregateFactory = aggregateFactory;
    }

    /**
     * Saves the uncommitted events of the aggregate to the event store.
     * Applies optimistic concurrency control using the expected version.
     *
     * @param aggregate the aggregate to save
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public final void save(T aggregate) {
        doSave(aggregate);
        afterSave(aggregate);
    }

    protected void doSave(T aggregate) {
        List<IDomainEvent> events = aggregate.getUncommittedEvents();
        if (events.isEmpty()) {
            return;
        }

        int expectedVersion = aggregate.getVersion() - events.size();
        eventStore.saveEvents(aggregateType.getSimpleName(), aggregate.getId().getValue().toString(), events, expectedVersion);

        if (eventPublisher != null) {
            eventPublisher.publishAll(events);
        }

        aggregate.markChangesAsCommitted();
    }

    protected void afterSave(T aggregate) {

    }

    @Override
    public T findById(ID id) {
        return findById(id, LocalDateTime.now());
    }

    /**
     * Retrieves and reconstructs an aggregate by its ID up to a specific point in time.
     *
     * @param id          the aggregate ID
     * @param occurredOn  the point in time to reconstruct the aggregate to
     * @return the reconstructed aggregate, or null if not found
     */
    @Override
    public T findById(ID id, LocalDateTime occurredOn) {
        return replay(aggregateFactory.get(), id, 0, Integer.MAX_VALUE, occurredOn);
    }

    @Override
    public T findById(ID id, int version) {
        return replay(aggregateFactory.get(), id, 0, version, LocalDateTime.now());
    }

    protected T replay(T aggregate, ID aggregateId, int fromVersion, int toVersion, LocalDateTime occurredOn) {
        String aggregateTypeName = aggregateType.getSimpleName();

        List<IDomainEvent> events = eventStore.getEventsForAggregate(aggregateTypeName, aggregateId.getValue().toString(), fromVersion, toVersion, occurredOn);;

        if (events == null || events.isEmpty()) {
            return null;
        }

        aggregate.replayEvents(events);

        return aggregate;
    }


}
