package com.realestate.erp.sms;

public record SmsMessage(
        String toMobile,
        String message
) {
}
