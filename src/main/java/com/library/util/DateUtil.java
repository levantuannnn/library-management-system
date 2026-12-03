package com.library.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Ngay thang: dinh dang chuan yyyy-MM-dd (khop input type=date va cot DATE cua MySQL). */
public final class DateUtil {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateUtil() {
    }

    /** Parse "yyyy-MM-dd", fallback "dd/MM/yyyy". Tra null neu rong, nem DateTimeParseException neu sai dinh dang. */
    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String t = text.trim();
        try {
            return LocalDate.parse(t, ISO);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(t, VN);
        }
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(ISO);
    }
}
