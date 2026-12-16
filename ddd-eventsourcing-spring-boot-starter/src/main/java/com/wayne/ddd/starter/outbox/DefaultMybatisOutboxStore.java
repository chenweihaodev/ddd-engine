package com.wayne.ddd.starter.outbox;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.starter.outbox.po.OutboxRecord;
import com.wayne.ddd.starter.outbox.po.OutboxRecordMapper;

public class DefaultMybatisOutboxStore extends MybatisOutboxStore<OutboxRecordMapper, OutboxRecord> {

    public DefaultMybatisOutboxStore(DomainEventCodec eventCodec) {
        super(eventCodec, OutboxRecord::new);
    }
}
