package com.realestate.erp.email;

import java.util.List;
import java.util.Map;

public record EmailMessage(
        String to,
        List<String> cc,
        List<String> bcc,
        String subject,
        String body,
        boolean html,
        Map<String, String> headers
) {

    public static EmailMessage of(String to, String subject, String body) {
        return new EmailMessage(to, List.of(), List.of(), subject, body, true, Map.of());
    }
}
