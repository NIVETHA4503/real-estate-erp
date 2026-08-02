package com.realestate.erp.audit;

import com.realestate.erp.constants.AppConstants;
import com.realestate.erp.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        Object result = joinPoint.proceed();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String action = auditable.action().isBlank() ? signature.getMethod().getName() : auditable.action();
        String resource = auditable.resource().isBlank()
                ? signature.getDeclaringType().getSimpleName()
                : auditable.resource();

        auditLogService.record(
                TenantContextHolder.getCompanyId(),
                resource,
                resource,
                action,
                null,
                "Completed successfully",
                resolveActor(),
                null);
        log.debug("Persisted audit via @Auditable: action={}, resource={}", action, resource);
        return result;
    }

    private String resolveActor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return AppConstants.SYSTEM_USER;
        }
        return authentication.getName();
    }
}
