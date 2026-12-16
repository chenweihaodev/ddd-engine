package com.wayne.ddd.core.event;

public interface DomainEventCodec {

    Class<? extends IDomainEvent> getEventClass(String eventType);

    String encode(IDomainEvent event);

    IDomainEvent decode(String content, String eventType);

    IDomainEvent decode(byte[] content, String eventType);

    <T extends IDomainEvent> T decode(String content, Class<T> clazz);

}
