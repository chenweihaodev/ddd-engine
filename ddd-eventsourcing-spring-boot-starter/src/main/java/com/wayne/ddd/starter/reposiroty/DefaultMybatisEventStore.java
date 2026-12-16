package com.wayne.ddd.starter.reposiroty;

import com.wayne.ddd.core.event.DomainEventCodec;
import com.wayne.ddd.starter.reposiroty.po.EventRecord;
import com.wayne.ddd.starter.reposiroty.po.EventRecordMapper;

public class DefaultMybatisEventStore extends MybatisEventStore<EventRecordMapper, EventRecord> {

    public DefaultMybatisEventStore(DomainEventCodec eventCodec) {
        super(eventCodec, EventRecord::new);
    }
}
