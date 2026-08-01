package com.realestate.erp.listener;

import com.realestate.erp.audit.AuditEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuditEventListener {

    @Async
    @EventListener
    public void onAuditEvent(AuditEvent event) {
        log.info("AUDIT action={} resource={} actor={} details={} at={}",
                event.action(),
                event.resource(),
                event.actor(),
                event.details(),
                event.occurredAt());
    }
}
