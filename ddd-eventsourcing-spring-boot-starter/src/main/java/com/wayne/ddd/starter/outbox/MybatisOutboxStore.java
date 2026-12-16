package com.wayne.ddd.starter.outbox;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.messaging.RemoteEvent;
import com.wayne.ddd.core.outbox.OutboxMessage;
import com.wayne.ddd.core.outbox.OutboxStatus;
import com.wayne.ddd.core.outbox.OutboxStore;
import com.wayne.ddd.starter.outbox.po.OutboxRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

public abstract class MybatisOutboxStore<M extends BaseMapper<E>, E extends OutboxRecord> extends ServiceImpl<M, E> implements OutboxStore {

    private final DomainEventCodec eventCodec;
    private final Supplier<E> outboxRecordFactory;

    public MybatisOutboxStore(DomainEventCodec eventCodec, Supplier<E> outboxRecordFactory) {
        this.eventCodec = eventCodec;
        this.outboxRecordFactory = outboxRecordFactory;
    }

    @Override
    public void save(OutboxMessage message) {
        super.save(toRecord(message));
    }

    @Override
    public void saveBatch(List<OutboxMessage> messages) {
        super.saveBatch(messages.stream().map(this::toRecord).toList());
    }

    @Override
    public boolean updateStatus(OutboxMessage message, OutboxStatus expectedStatus) {
        return super.update(Wrappers.<E>lambdaUpdate()
                .eq(OutboxRecord::getEventId, message.getEventId())
                .eq(OutboxRecord::getStatus, expectedStatus)
                .set(OutboxRecord::getStatus, message.getStatus())
                .set(OutboxRecord::getRetryCount, message.getRetryCount())
                .set(OutboxRecord::getLastError, message.getLastError())
                .set(OutboxRecord::getScheduledAfter, message.getNextRetryTime())
                .set(OutboxRecord::getProcessedAt, message.getProcessedAt()));
    }

    @Override
    public List<OutboxMessage> findPending(int limit) {
        return super.page(Page.of(1, limit), Wrappers.<E>lambdaQuery()
                .eq(OutboxRecord::getStatus, OutboxStatus.PENDING)
                .orderByAsc(OutboxRecord::getCreateTime)
        ).getRecords().stream().map(this::toMessage).toList();
    }

    @Override
    public List<OutboxMessage> findRetryable(int limit, int retryCount, LocalDateTime now) {
        return super.page(Page.of(1, limit), Wrappers.<E>lambdaQuery()
                .eq(OutboxRecord::getStatus, OutboxStatus.FAILED)
                .lt(OutboxRecord::getRetryCount, retryCount)
                .le(OutboxRecord::getScheduledAfter, now)
                .orderByAsc(OutboxRecord::getScheduledAfter)
        ).getRecords().stream().map(this::toMessage).toList();
    }

    @Override
    public int deleteProcessedBefore(LocalDateTime time) {
        return super.baseMapper.delete(Wrappers.<E>lambdaQuery()
                .eq(OutboxRecord::getStatus, OutboxStatus.PROCESSED)
                .lt(OutboxRecord::getProcessedAt, time));
    }

    protected E toRecord(OutboxMessage message) {
        IDomainEvent event = message.getPayload() instanceof RemoteEvent remoteEvent ? remoteEvent.getOriginal() : message.getPayload();
        E e = outboxRecordFactory.get();
        e.setAggregateType(event.aggregateType());
        e.setAggregateId(event.aggregateId());
        e.setEventId(event.eventId());
        e.setVersion(event.version());
        e.setEventType(event.eventType());
        e.setEventData(eventCodec.encode(message.getPayload()));
        e.setRemote(message.getPayload() instanceof RemoteEvent);
        e.setStatus(message.getStatus());
        e.setRetryCount(message.getRetryCount());
        e.setLastError(message.getLastError());
        e.setOccurredOn(event.occurredOn());
        e.setProcessedAt(message.getProcessedAt());
        e.setScheduledAfter(message.getNextRetryTime());
        toRecordExtend(message, e);
        return e;
    }

    private OutboxMessage toMessage(E record) {
        IDomainEvent event = eventCodec.decode(record.getEventData(), record.getEventType());
        return OutboxMessage.reconstruct(
                record.isRemote() ? RemoteEvent.of(event) : event,
                record.getStatus(),
                record.getRetryCount(),
                record.getLastError(),
                record.getScheduledAfter(),
                record.getProcessedAt());
    }

    protected void toRecordExtend(OutboxMessage message, E record) {

    }
}
