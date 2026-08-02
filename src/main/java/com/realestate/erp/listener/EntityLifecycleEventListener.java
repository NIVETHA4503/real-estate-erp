package com.realestate.erp.listener;

import com.realestate.erp.audit.AuditLogService;
import com.realestate.erp.common.RequestContext;
import com.realestate.erp.common.RequestContextHolder;
import com.realestate.erp.events.payload.EntityLifecycleEvent;
import com.realestate.erp.notification.NotificationChannel;
import com.realestate.erp.notification.NotificationRequest;
import com.realestate.erp.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Example event pipeline:
 * Entity created/updated/deleted -> Audit + optional notification.
 * Business services stay clean by publishing events only.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EntityLifecycleEventListener {

    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEntityLifecycle(EntityLifecycleEvent event) {
        String ip = null;
        RequestContext ctx = RequestContextHolder.get();
        if (ctx != null) {
            // IP is resolved by filter into headers later; keep null-safe for foundation
            ip = null;
        }
        auditLogService.record(event, ip);
        log.debug("Audited {} on {} ({})", event.operation(), event.entityName(), event.entityPublicId());

        // Demo fan-out hook — real recipient resolution belongs in business modules
        if ("CREATE".equals(event.operation()) && "Company".equals(event.entityName())) {
            notificationService.notify(
                    NotificationRequest.simple(
                            "ops@realestate-erp.com",
                            "New company onboarded",
                            "Company created: " + event.newValue()),
                    NotificationChannel.EMAIL);
        }
    }
}
