package com.wayne.ddd.demo.domain.event;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;

import java.math.BigDecimal;

@DomainEvent(useOutbox = true, deliveryTypes = {EventDeliveryType.LOCAL, EventDeliveryType.REMOTE})
public record WalletWithdrawnEvent(
        EventMetadata metadata, BigDecimal amount
) implements IDomainEvent {

    public static WalletWithdrawnEvent of(BigDecimal amount) {
        return new WalletWithdrawnEvent(null, amount);
    }

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        return new WalletWithdrawnEvent(metadata, amount);
    }
}
