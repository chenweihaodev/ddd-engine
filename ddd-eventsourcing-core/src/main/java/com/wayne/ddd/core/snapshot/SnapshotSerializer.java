package com.wayne.ddd.core.snapshot;

public interface SnapshotSerializer {

    String serialize(Snapshot snapshot);

    <T extends Snapshot> T deserialize(String content, Class<T> clazz);

    boolean supports(Class<? extends Snapshot> clazz);
}
