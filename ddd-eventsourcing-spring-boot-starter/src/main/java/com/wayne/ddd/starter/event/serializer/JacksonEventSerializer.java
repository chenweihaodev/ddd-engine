package com.wayne.ddd.starter.event.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wayne.ddd.core.event.DomainEventSerializer;
import com.wayne.ddd.core.event.IDomainEvent;

public class JacksonEventSerializer implements DomainEventSerializer {
    private final ObjectMapper objectMapper;

    public JacksonEventSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String serialize(IDomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event: " + event, e);
        }
    }

    @Override
    public <T extends IDomainEvent> T deserialize(String content, Class<T> clazz) {
        try {
            return objectMapper.readValue(content, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize event", e);
        }
    }

    @Override
    public boolean supports(Class<? extends IDomainEvent> clazz) {
        return true;
    }
}
