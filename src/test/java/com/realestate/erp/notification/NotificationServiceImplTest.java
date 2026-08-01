package com.realestate.erp.notification;

import com.realestate.erp.email.EmailService;
import com.realestate.erp.notification.strategy.EmailNotificationStrategy;
import com.realestate.erp.notification.strategy.PushNotificationStrategy;
import com.realestate.erp.notification.strategy.SmsNotificationStrategy;
import com.realestate.erp.notification.strategy.WhatsAppNotificationStrategy;
import com.realestate.erp.sms.SmsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private EmailService emailService;

    @Mock
    private SmsService smsService;

    @Test
    void dispatchesToRequestedChannels() {
        NotificationService service = new NotificationServiceImpl(List.of(
                new EmailNotificationStrategy(emailService),
                new SmsNotificationStrategy(smsService),
                new WhatsAppNotificationStrategy(),
                new PushNotificationStrategy()));

        service.notify(
                NotificationRequest.simple("user@example.com", "Hello", "Body"),
                NotificationChannel.EMAIL,
                NotificationChannel.SMS);

        verify(emailService).send(any());
        verify(smsService).send(any());
    }
}
