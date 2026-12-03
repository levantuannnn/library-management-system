package com.library.util;

import com.library.exception.ValidationException;

import java.util.regex.Pattern;

/** Validation co ban dung chung (email, ISBN, SDT, bat buoc nhap). */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    // SDT Viet Nam: 0xxxxxxxxx (10 so) hoac +84xxxxxxxxx
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+84|0)(3|5|7|8|9)[0-9]{8}$");

    private ValidationUtil() {
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String e = email.trim();
        if (!EMAIL_PATTERN.matcher(e).matches()) {
            return false;
        }
        if (e.contains("..")) {
            return false;
        }
        String[] parts = e.split("@");
        if (parts.length != 2) {
            return false;
        }
        String local = parts[0];
        String domain = parts[1];
        if (local.startsWith(".") || local.endsWith(".")) {
            return false;
        }
        if (domain.startsWith(".") || domain.endsWith(".") || domain.startsWith("-") || domain.endsWith("-")) {
            return false;
        }
        return true;
    }

    public static boolean isValidPhone(String phone) {
        // Khong tu dong loai bo khoang trang/dau gach: SDT luu dang chuan 10 so (0xxxxxxxxx) hoac +84xxxxxxxxx.
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** ISBN-10 hoac ISBN-13 (cho phep dau '-' / khoang trang), kiem tra checksum. */
    public static boolean isValidIsbn(String isbn) {
        if (isbn == null) {
            return false;
        }
        String digits = isbn.trim().replaceAll("[-\\s]", "");
        if (digits.length() == 10) {
            return isValidIsbn10(digits);
        }
        if (digits.length() == 13) {
            return isValidIsbn13(digits);
        }
        return false;
    }

    private static boolean isValidIsbn10(String s) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            sum += (c - '0') * (10 - i);
        }
        char last = s.charAt(9);
        int check;
        if (last == 'X' || last == 'x') {
            check = 10;
        } else if (Character.isDigit(last)) {
            check = last - '0';
        } else {
            return false;
        }
        sum += check;
        return sum % 11 == 0;
    }

    private static boolean isValidIsbn13(String s) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char c = s.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int d = c - '0';
            sum += (i % 2 == 0) ? d : d * 3;
        }
        return sum % 10 == 0;
    }

    public static void requireNonBlank(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " khong duoc de trong");
        }
    }
}
