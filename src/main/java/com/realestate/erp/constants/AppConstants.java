package com.realestate.erp.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AppConstants {

    public static final String SYSTEM_USER = "SYSTEM";
    public static final String TIMEZONE_UTC = "UTC";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String SOFT_DELETE_FILTER = "deletedAtFilter";
    public static final String HEADER_COMPANY_PUBLIC_ID = "X-Company-Id";
}
