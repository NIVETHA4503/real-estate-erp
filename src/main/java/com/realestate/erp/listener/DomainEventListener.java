package com.realestate.erp.listener;

import com.realestate.erp.events.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DomainEventListener {

    @Async
    @EventListener
    public void onDomainEvent(DomainEvent event) {
        log.debug("Domain event received: type={} id={} at={}",
                event.eventType(), event.eventId(), event.occurredAt());
    }
}
