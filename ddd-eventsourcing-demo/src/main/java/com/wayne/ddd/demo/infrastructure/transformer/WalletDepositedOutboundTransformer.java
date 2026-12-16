package com.wayne.ddd.demo.infrastructure.transformer;

import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.core.event.messaging.OutboundEventTransformer;
import com.wayne.ddd.demo.domain.event.WalletDepositedEvent;
import org.springframework.stereotype.Component;

@Component
public class WalletDepositedOutboundTransformer implements OutboundEventTransformer {
    @Override
    public boolean supports(IDomainEvent event) {
        return event instanceof WalletDepositedEvent;
    }

    @Override
    public IDomainEvent transform(IDomainEvent event) {
        if (event instanceof WalletDepositedEvent innerEvent) {
            EventMetadata metadata = innerEvent.metadata();
            return new WalletDepositedContract(
                    EventMetadata.of(metadata.eventId(), WalletDepositedContract.class.getSimpleName(), metadata.aggregateType(), metadata.aggregateId(), metadata.version()),
                    innerEvent.aggregateId(), innerEvent.amount());
        }
        return event;
    }
}
