package com.wayne.ddd.demo.domain.event;

import com.wayne.ddd.core.event.DomainEvent;
import com.wayne.ddd.core.event.EventDeliveryType;
import com.wayne.ddd.core.event.EventMetadata;
import com.wayne.ddd.core.event.IDomainEvent;
import com.wayne.ddd.demo.domain.model.WalletId;

@DomainEvent(useOutbox = true, deliveryTypes = {EventDeliveryType.LOCAL})
public record WalletCreatedEvent(
        EventMetadata metadata, WalletId walletId
) implements IDomainEvent {

    public static WalletCreatedEvent of(WalletId walletId) {
        return new WalletCreatedEvent(null, walletId);
    }

    @Override
    public EventMetadata metadata() {
        return metadata;
    }

    @Override
    public IDomainEvent withMetadata(EventMetadata metadata) {
        return new WalletCreatedEvent(metadata, this.walletId);
    }
}
