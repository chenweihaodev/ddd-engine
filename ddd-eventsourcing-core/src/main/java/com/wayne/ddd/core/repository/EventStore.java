package com.wayne.ddd.core.repository;

import com.wayne.ddd.core.event.IDomainEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface EventStore {

    void saveEvents(String aggregateType, String aggregateId, List<IDomainEvent> events, int expectedVersion);

    List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId, int fromVersion, int toVersion, LocalDateTime toOccurredOn);

    default List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId) {
        return getEventsForAggregate(aggregateType, aggregateId, 0, Integer.MAX_VALUE, LocalDateTime.now());
    }

    default List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId, int fromVersion) {
        return getEventsForAggregate(aggregateType, aggregateId, fromVersion, Integer.MAX_VALUE, LocalDateTime.now());
    }

    default List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId, LocalDateTime toOccurredOn) {
        return getEventsForAggregate(aggregateType, aggregateId, 0, Integer.MAX_VALUE, toOccurredOn);
    }

    default List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId, int fromVersion, LocalDateTime toOccurredOn) {
        return getEventsForAggregate(aggregateType, aggregateId, fromVersion, Integer.MAX_VALUE, toOccurredOn);
    }

}
