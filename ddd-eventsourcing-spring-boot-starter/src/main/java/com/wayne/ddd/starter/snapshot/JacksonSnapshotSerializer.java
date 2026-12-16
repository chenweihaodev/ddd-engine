package com.wayne.ddd.starter.snapshot;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wayne.ddd.core.snapshot.Snapshot;
import com.wayne.ddd.core.snapshot.SnapshotSerializer;

public class JacksonSnapshotSerializer implements SnapshotSerializer {
    private final ObjectMapper objectMapper;

    public JacksonSnapshotSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String serialize(Snapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize snapshot: " + snapshot, e);
        }
    }

    @Override
    public <T extends Snapshot> T deserialize(String content, Class<T> clazz) {
        try {
            return objectMapper.readValue(content, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize snapshot: " + content, e);
        }
    }

    @Override
    public boolean supports(Class<? extends Snapshot> clazz) {
        return true;
    }
}
