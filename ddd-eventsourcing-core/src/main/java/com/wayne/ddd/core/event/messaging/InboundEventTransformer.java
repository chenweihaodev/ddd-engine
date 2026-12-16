package com.wayne.ddd.core.event.messaging;

import com.wayne.ddd.core.event.IDomainEvent;

public interface InboundEventTransformer {

    boolean supports(IDomainEvent event);

    IDomainEvent transform(IDomainEvent event);
}
