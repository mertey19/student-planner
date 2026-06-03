package com.ohmmycode.deadlinemanager.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

public final class DateTimeUtils {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private DateTimeUtils() {
    }

    public static long daysRemaining(LocalDate dueDate, LocalDate today) {
        if (dueDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(today, dueDate);
    }

    public static boolean isToday(LocalDate date, LocalDate today) {
        return date != null && date.equals(today);
    }

    public static boolean isOverdue(LocalDate dueDate, LocalDate today) {
        return dueDate != null && dueDate.isBefore(today);
    }

    public static boolean isDueSoon(LocalDate dueDate, LocalDate today, int thresholdDays) {
        if (dueDate == null) {
            return false;
        }
        long days = daysRemaining(dueDate, today);
        return days > 0 && days <= thresholdDays;
    }

    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(I18n.locale()));
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_FORMAT);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "" : time.format(TIME_FORMAT);
    }

    public static LocalDate startOfWeek(LocalDate date) {
        return date.minusDays(date.getDayOfWeek().getValue() - 1L);
    }

    public static LocalDate endOfWeek(LocalDate date) {
        return startOfWeek(date).plusDays(6);
    }
}
