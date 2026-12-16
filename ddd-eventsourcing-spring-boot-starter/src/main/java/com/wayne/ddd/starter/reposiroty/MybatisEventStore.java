package com.wayne.ddd.starter.reposiroty;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.exception.OptimisticConcurrencyException;
import com.wayne.ddd.core.repository.EventStore;
import com.wayne.ddd.starter.reposiroty.po.EventRecord;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

public abstract class MybatisEventStore<M extends BaseMapper<E>, E extends EventRecord> extends ServiceImpl<M, E> implements EventStore {

    private final DomainEventCodec eventCodec;
    private final Supplier<E> eventRecordFactory;

    public MybatisEventStore(DomainEventCodec eventCodec, Supplier<E> eventRecordFactory) {
        this.eventCodec = eventCodec;
        this.eventRecordFactory = eventRecordFactory;
    }

    @Override
    public void saveEvents(String aggregateType, String aggregateId, List<IDomainEvent> events, int expectedVersion) {
        if (CollectionUtils.isEmpty(events)) return;

        List<E> records = events.stream().map(this::toEventRecord).toList();

        try {
            this.saveBatch(records);
        } catch (DuplicateKeyException e) {
            throw new OptimisticConcurrencyException(
                    String.format("Concurrency conflict for aggregate [%s:%s]. Expected version: %d",
                            aggregateType, aggregateId, expectedVersion)
            );
        }
    }

    @Override
    public List<IDomainEvent> getEventsForAggregate(String aggregateType, String aggregateId, int fromVersion, int toVersion, LocalDateTime toOccurredOn) {
        List<E> records = this.baseMapper.selectList(Wrappers.<E>lambdaQuery()
                .eq(EventRecord::getAggregateType, aggregateType)
                .eq(EventRecord::getAggregateId, aggregateId)
                .between(EventRecord::getVersion, fromVersion, toVersion)
                .le(toOccurredOn != null, EventRecord::getOccurredOn, toOccurredOn));
        if (CollectionUtils.isEmpty(records)) {
            return List.of();
        }
        return records.stream().map(this::toDomainEvent).toList();
    }

    protected E toEventRecord(IDomainEvent event) {
        String eventData = eventCodec.encode(event);
        E e = eventRecordFactory.get();
        e.setEventId(event.eventId());
        e.setAggregateType(event.aggregateType());
        e.setAggregateId(event.aggregateId());
        e.setEventType(event.eventType());
        e.setEventData(eventData);
        e.setVersion(event.version());
        e.setOccurredOn(event.occurredOn());
        toEventRecordExtend(event, e);
        return e;
    }

    private IDomainEvent toDomainEvent(E record) {
        return eventCodec.decode(record.getEventData(), record.getEventType());
    }

    protected void toEventRecordExtend(IDomainEvent event, E eventRecord) {

    }
}
