package com.wayne.ddd.starter.snapshot;

import com.wayne.ddd.core.snapshot.SnapshotSerializer;
import com.wayne.ddd.starter.snapshot.po.SnapshotRecord;
import com.wayne.ddd.starter.snapshot.po.SnapshotRecordMapper;

public class DefaultMybatisSnapshotStore extends MybatisSnapshotStore<SnapshotRecordMapper, SnapshotRecord> {

    public DefaultMybatisSnapshotStore(SnapshotSerializer snapshotSerializer) {
        super(snapshotSerializer, SnapshotRecord::new);
    }
}
