package com.personal.scaffold.common.util;

import cn.hutool.core.date.DatePattern;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public final class DateUtil {
    private static final DateTimeFormatter NORM_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);

    private DateUtil() {
    }

    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        return cn.hutool.core.date.DateUtil.format(date, DatePattern.NORM_DATETIME_PATTERN);
    }

    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(NORM_DATE_TIME_FORMATTER);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    public static Date parse(String dateTime) {
        if (dateTime == null || dateTime.isBlank()) {
            return null;
        }
        return cn.hutool.core.date.DateUtil.parse(dateTime, DatePattern.NORM_DATETIME_PATTERN);
    }
}
