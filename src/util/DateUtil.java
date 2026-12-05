package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// date and time
public class DateUtil {
    public static final String STANDARD_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DISPLAY_PATTERN = "dd MMM yyyy, hh:mm a";

    private static final DateTimeFormatter STANDARD_FORMATTER = DateTimeFormatter.ofPattern(STANDARD_PATTERN);
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern(DISPLAY_PATTERN);

    private DateUtil() {
    }

    public static String now() {
        return LocalDateTime.now().format(STANDARD_FORMATTER);
    }

    public static String formatForDisplay(String standardDateStr) {
        if (standardDateStr == null || standardDateStr.trim().isEmpty()) {
            return "-";
        }
        try {
            LocalDateTime dateTime = LocalDateTime.parse(standardDateStr, STANDARD_FORMATTER);
            return dateTime.format(DISPLAY_FORMATTER);
        } catch (Exception e) {
            return standardDateStr;
        }
    }
}
