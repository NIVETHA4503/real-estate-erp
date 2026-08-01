package com.realestate.erp.notification.strategy;

import com.realestate.erp.notification.NotificationChannel;
import com.realestate.erp.notification.NotificationRequest;
import com.realestate.erp.notification.NotificationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PushNotificationStrategy implements NotificationStrategy {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.PUSH;
    }

    @Override
    public void send(NotificationRequest request) {
        log.info("PUSH (stub) to={} subject={}", request.recipient(), request.subject());
    }
}
