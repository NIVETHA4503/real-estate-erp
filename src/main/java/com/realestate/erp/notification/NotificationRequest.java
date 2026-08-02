package com.realestate.erp.notification;

import java.util.Map;
import java.util.UUID;

public record NotificationRequest(
        UUID companyPublicId,
        String recipient,
        String subject,
        String message,
        String templateCode,
        Map<String, Object> attributes
) {

    public static NotificationRequest simple(String recipient, String subject, String message) {
        return new NotificationRequest(null, recipient, subject, message, null, Map.of());
    }
}
