package com.realestate.erp.notification;

/**
 * Strategy for a single notification channel.
 */
public interface NotificationStrategy {

    NotificationChannel getChannel();

    void send(NotificationRequest request);

    default boolean supports(NotificationChannel channel) {
        return getChannel() == channel;
    }
}
