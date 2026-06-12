package org.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtils {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }

        return LocalDate.parse(date.trim(), DATE_FORMATTER);
    }

    public static boolean isBetween(LocalDate targetDate,
                                    LocalDate startDate,
                                    LocalDate endDate) {

        return !targetDate.isBefore(startDate)
                && !targetDate.isAfter(endDate);
    }
}
