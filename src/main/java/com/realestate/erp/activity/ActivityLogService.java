package com.realestate.erp.activity;

import com.realestate.erp.entity.ActivityLog;
import com.realestate.erp.enums.ActivityType;
import com.realestate.erp.repository.ActivityLogRepository;
import com.realestate.erp.repository.CompanyRepository;
import com.realestate.erp.tenant.TenantContextHolder;
import com.realestate.erp.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public void log(ActivityType activityType, String module, String description, String ipAddress, String userAgent) {
        ActivityLog activity = new ActivityLog();
        Long companyId = TenantContextHolder.getCompanyId();
        if (companyId != null) {
            companyRepository.findById(companyId).ifPresent(activity::setCompany);
        }
        activity.setActivityType(activityType.name());
        activity.setModule(module);
        activity.setDescription(description);
        activity.setPerformedBy(SecurityUtils.getCurrentUsername());
        activity.setIpAddress(ipAddress);
        activity.setUserAgent(userAgent);
        activityLogRepository.save(activity);
    }

    @Transactional
    public void logLogin(String ipAddress, String userAgent) {
        log(ActivityType.LOGIN, "SECURITY", "User logged in", ipAddress, userAgent);
    }

    @Transactional
    public void logLogout(String ipAddress, String userAgent) {
        log(ActivityType.LOGOUT, "SECURITY", "User logged out", ipAddress, userAgent);
    }

    @Transactional
    public void logDownload(String module, String description, String ipAddress) {
        log(ActivityType.DOWNLOAD_DOCUMENT, module, description, ipAddress, null);
    }

    @Transactional
    public void logUpload(String module, String description, String ipAddress) {
        log(ActivityType.UPLOAD_DOCUMENT, module, description, ipAddress, null);
    }

    @Transactional
    public void logReport(String module, String description, String ipAddress) {
        log(ActivityType.GENERATE_REPORT, module, description, ipAddress, null);
    }
}
