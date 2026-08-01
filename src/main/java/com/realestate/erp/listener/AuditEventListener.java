package com.realestate.erp.listener;

import com.realestate.erp.audit.AuditEvent;
import com.realestate.erp.audit.AuditLogService;
import com.realestate.erp.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditEventListener {

    private final AuditLogService auditLogService;

    @Async
    @EventListener
    public void onAuditEvent(AuditEvent event) {
        auditLogService.record(
                TenantContextHolder.getCompanyId(),
                event.resource(),
                event.resource(),
                event.action(),
                null,
                event.details(),
                event.actor(),
                null);
        log.debug("AuditEvent persisted: action={} resource={}", event.action(), event.resource());
    }
}
