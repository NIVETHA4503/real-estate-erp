package com.realestate.erp.audit;

import com.realestate.erp.entity.AuditLog;
import com.realestate.erp.entity.Company;
import com.realestate.erp.events.payload.EntityLifecycleEvent;
import com.realestate.erp.repository.AuditLogRepository;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public void record(
            Long companyId,
            String module,
            String entityName,
            String operation,
            String oldValue,
            String newValue,
            String performedBy,
            String ipAddress) {
        AuditLog log = new AuditLog();
        if (companyId != null) {
            companyRepository.findById(companyId).ifPresent(log::setCompany);
        }
        log.setModule(module);
        log.setEntityName(entityName);
        log.setOperation(operation);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setPerformedBy(performedBy == null ? SecurityUtils.getCurrentUsername() : performedBy);
        log.setIpAddress(ipAddress);
        auditLogRepository.save(log);
    }

    @Transactional
    public void record(EntityLifecycleEvent event, String ipAddress) {
        record(
                event.companyId(),
                event.module(),
                event.entityName(),
                event.operation(),
                event.oldValue(),
                event.newValue(),
                event.performedBy(),
                ipAddress);
    }

    @Transactional
    public void recordForCompany(
            Company company,
            String module,
            String entityName,
            String operation,
            String oldValue,
            String newValue) {
        AuditLog log = new AuditLog();
        log.setCompany(company);
        log.setModule(module);
        log.setEntityName(entityName);
        log.setOperation(operation);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setPerformedBy(SecurityUtils.getCurrentUsername());
        auditLogRepository.save(log);
    }
}
