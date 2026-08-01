package com.realestate.erp.notification.strategy;

import com.realestate.erp.notification.NotificationChannel;
import com.realestate.erp.notification.NotificationRequest;
import com.realestate.erp.notification.NotificationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WhatsAppNotificationStrategy implements NotificationStrategy {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.WHATSAPP;
    }

    @Override
    public void send(NotificationRequest request) {
        log.info("WHATSAPP (stub) to={} messageLength={}",
                request.recipient(),
                request.message() == null ? 0 : request.message().length());
    }
}
