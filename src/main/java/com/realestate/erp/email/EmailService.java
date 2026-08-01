package com.realestate.erp.email;

/**
 * Email port. SMTP / SendGrid / SES implementations plug in later.
 */
public interface EmailService {

    void send(EmailMessage message);
}
