package com.wayne.ddd.demo.infrastructure.transformer;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

import java.math.BigDecimal;

@DomainEvent
public record WalletDepositedContract(
        EventMetadata metadata, String walletId, BigDecimal depositAmount
) implements IDomainEvent {

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        return null;
    }
}
