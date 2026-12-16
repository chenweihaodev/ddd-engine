package com.wayne.ddd.starter.snapshot;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.SnapshotSerializer;
import com.wayne.ddd.core.snapshot.SnapshotStore;
import com.wayne.ddd.starter.snapshot.po.SnapshotRecord;

import java.time.LocalDateTime;
import java.util.function.Supplier;

public abstract class MybatisSnapshotStore<M extends BaseMapper<E>, E extends SnapshotRecord> extends ServiceImpl<M, E> implements SnapshotStore {

    private final SnapshotSerializer snapshotSerializer;
    private final Supplier<E> eventRecordFactory;

    public MybatisSnapshotStore(SnapshotSerializer snapshotSerializer, Supplier<E> eventRecordFactory) {
        this.snapshotSerializer = snapshotSerializer;
        this.eventRecordFactory = eventRecordFactory;
    }

    @Override
    public void save(Snapshot snapshot) {
        this.save(toSnapshotRecord(snapshot));
    }

    @Override
    public <T extends Snapshot> T get(String aggregateType, String aggregateId, Class<T> clazz) {
        return doGet(aggregateType, aggregateId, -1, null, clazz);
    }

    @Override
    public <T extends Snapshot> T get(String aggregateType, String aggregateId, long version, Class<T> clazz) {
        return doGet(aggregateType, aggregateId, version, null, clazz);
    }

    @Override
    public <T extends Snapshot> T get(String aggregateType, String aggregateId, LocalDateTime occurredOn, Class<T> clazz) {
        return doGet(aggregateType, aggregateId, -1, occurredOn, clazz);
    }

    private <T extends Snapshot> T doGet(String aggregateType, String aggregateId, long version, LocalDateTime occurredOn, Class<T> clazz) {
        E record = this.baseMapper.selectOne(Wrappers.<E>lambdaQuery()
                .eq(SnapshotRecord::getAggregateType, aggregateType)
                .eq(SnapshotRecord::getAggregateId, aggregateId)
                .le(version >= 0, SnapshotRecord::getVersion, version)
                .le(occurredOn != null, SnapshotRecord::getOccurredOn, occurredOn)
                .orderByDesc(SnapshotRecord::getVersion, SnapshotRecord::getOccurredOn)
                .last("limit 1"));
        return record != null ? toAggregateSnapshot(record, clazz) : null;
    }

    protected E toSnapshotRecord(Snapshot snapshot) {
        String snapshotData = snapshotSerializer.serialize(snapshot);
        E e = eventRecordFactory.get();
        e.setAggregateType(snapshot.aggregateType());
        e.setAggregateId(snapshot.aggregateId());
        e.setSnapshotData(snapshotData);
        e.setVersion(snapshot.version());
        e.setOccurredOn(snapshot.occurredOn());
        toSnapshotRecordExtend(snapshot, e);
        return e;
    }

    private <T extends Snapshot> T toAggregateSnapshot(E record, Class<T> clazz) {
        return snapshotSerializer.deserialize(record.getSnapshotData(), clazz);
    }

    protected void toSnapshotRecordExtend(Snapshot snapshot, E snapshotRecord) {

    }
}
