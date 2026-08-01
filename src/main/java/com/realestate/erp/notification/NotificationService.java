package com.realestate.erp.notification;

/**
 * Facade that dispatches notifications across one or more channels.
 */
public interface NotificationService {

    void notify(NotificationRequest request, NotificationChannel... channels);
}
