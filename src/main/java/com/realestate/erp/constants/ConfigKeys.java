package com.realestate.erp.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigKeys {

    public static final String GST_ENABLED = "GST_ENABLED";
    public static final String DEFAULT_CURRENCY = "DEFAULT_CURRENCY";
    public static final String DEFAULT_TIMEZONE = "DEFAULT_TIMEZONE";
    public static final String SMTP_HOST = "SMTP_HOST";
    public static final String SMTP_PORT = "SMTP_PORT";
    public static final String SMTP_USERNAME = "SMTP_USERNAME";
    public static final String OTP_EXPIRY_SECONDS = "OTP_EXPIRY_SECONDS";
    public static final String MAX_LOGIN_ATTEMPTS = "MAX_LOGIN_ATTEMPTS";
    public static final String ACCOUNT_LOCK_MINUTES = "ACCOUNT_LOCK_MINUTES";
    public static final String PASSWORD_RESET_EXPIRY_MINUTES = "PASSWORD_RESET_EXPIRY_MINUTES";
}
