package com.realestate.erp.util;

import com.realestate.erp.constants.AppConstants;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateTimeUtils {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(AppConstants.DATE_TIME_PATTERN).withZone(ZoneOffset.UTC);

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(AppConstants.DATE_PATTERN);

    public static Instant nowUtc() {
        return Instant.now();
    }

    public static ZonedDateTime nowZonedUtc() {
        return ZonedDateTime.now(ZoneOffset.UTC);
    }

    public static String formatInstant(Instant instant) {
        return instant == null ? null : DATE_TIME_FORMATTER.format(instant);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? null : DATE_FORMATTER.format(date);
    }

    public static LocalDate toLocalDate(Instant instant) {
        return instant == null ? null : LocalDate.ofInstant(instant, ZoneOffset.UTC);
    }
}
