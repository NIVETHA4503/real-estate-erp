package com.realestate.erp.notification.strategy;

import com.realestate.erp.notification.NotificationChannel;
import com.realestate.erp.notification.NotificationRequest;
import com.realestate.erp.notification.NotificationStrategy;
import com.realestate.erp.sms.SmsMessage;
import com.realestate.erp.sms.SmsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmsNotificationStrategy implements NotificationStrategy {

    private final SmsService smsService;

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(NotificationRequest request) {
        smsService.send(new SmsMessage(request.recipient(), request.message()));
    }
}
