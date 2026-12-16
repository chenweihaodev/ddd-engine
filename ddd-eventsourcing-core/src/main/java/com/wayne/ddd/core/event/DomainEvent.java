package com.wayne.ddd.core.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as a Domain Event.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DomainEvent {

    /**
     * The unique type name of the event.
     * If left empty, the framework will use the fully qualified class name.
     * e.g., @DomainEvent("account.created")
     */
    String value() default "";

    /**
     * Whether to publish this event via the Outbox pattern to guarantee reliable delivery.
     */
    boolean useOutbox() default false;

    /**
     * The deliveryTypes used to dispatch this event.
     */
    EventDeliveryType[] deliveryTypes() default EventDeliveryType.LOCAL;
}
