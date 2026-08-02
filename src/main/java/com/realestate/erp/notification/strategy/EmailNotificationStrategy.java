package com.realestate.erp.notification.strategy;

import com.realestate.erp.email.EmailMessage;
import com.realestate.erp.email.EmailService;
import com.realestate.erp.notification.NotificationChannel;
import com.realestate.erp.notification.NotificationRequest;
import com.realestate.erp.notification.NotificationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailNotificationStrategy implements NotificationStrategy {

    private final EmailService emailService;

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(NotificationRequest request) {
        emailService.send(EmailMessage.of(request.recipient(), request.subject(), request.message()));
    }
}
