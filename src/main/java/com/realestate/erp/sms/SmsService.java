package com.realestate.erp.sms;

/**
 * SMS port. Twilio / MSG91 / SNS implementations plug in later.
 */
public interface SmsService {

    void send(SmsMessage message);
}
