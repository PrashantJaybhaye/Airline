package com.airline.management.util;

import com.airline.management.constant.Constant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Generic reusable string and date formatting utilities.
 */
public final class CommonUtil {

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern(Constant.DISPLAY_DATE_PATTERN, Locale.ENGLISH);

    private CommonUtil() {
    }

    public static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Converts ISO HTML date input (yyyy-MM-dd) to dd-MMM-yyyy to stay consistent
     * with existing MySQL reservation records, or preserves already formatted values.
     */
    public static String formatTravelDate(String rawDate) {
        String trimmed = safeTrim(rawDate);
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        try {
            LocalDate isoDate = LocalDate.parse(trimmed);
            return isoDate.format(DISPLAY_FORMATTER);
        } catch (DateTimeParseException ignored) {
            return trimmed;
        }
    }
}
