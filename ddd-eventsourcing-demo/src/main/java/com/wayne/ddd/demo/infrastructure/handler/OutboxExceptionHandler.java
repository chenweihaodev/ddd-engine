package com.wayne.ddd.demo.infrastructure.handler;

import com.wayne.ddd.core.outbox.OutboxExceptionEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OutboxExceptionHandler {

    @EventListener(OutboxExceptionEvent.class)
    public void on(OutboxExceptionEvent exceptionEvent) {
        log.warn(exceptionEvent.toString());
    }
}
