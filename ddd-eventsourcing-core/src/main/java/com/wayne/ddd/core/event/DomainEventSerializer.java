package com.wayne.ddd.core.event;

public interface DomainEventSerializer {

    String serialize(IDomainEvent event);

    <T extends IDomainEvent> T deserialize(String content, Class<T> clazz);

    boolean supports(Class<? extends IDomainEvent> clazz);
}
