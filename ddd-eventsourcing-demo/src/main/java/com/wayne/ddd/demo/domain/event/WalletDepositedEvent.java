package com.wayne.ddd.demo.domain.event;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

import java.math.BigDecimal;

@DomainEvent(useOutbox = true, deliveryTypes = {EventDeliveryType.LOCAL, EventDeliveryType.REMOTE})
public record WalletDepositedEvent(
        EventMetadata metadata, BigDecimal amount
) implements IDomainEvent {

    public static WalletDepositedEvent of(BigDecimal amount) {
        return new WalletDepositedEvent(null, amount);
    }

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        return new WalletDepositedEvent(metadata, amount);
    }
}
