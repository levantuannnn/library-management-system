package com.library.validation;

import com.library.exception.ValidationException;
import com.library.util.ValidationUtil;

/** Helper validation dung chung cho cac Validator cu the. */
public final class Validator {

    private Validator() {
    }

    public static void requireNonBlank(String field, String value) {
        ValidationUtil.requireNonBlank(field, value);
    }

    public static void requireEmail(String field, String value) {
        requireNonBlank(field, value);
        if (!ValidationUtil.isValidEmail(value)) {
            throw new ValidationException(field + " khong dung dinh dang email");
        }
    }

    public static void requirePhone(String field, String value) {
        if (value == null || value.isBlank()) {
            return; // SDT khong bat buoc o mot so form; neu co thi phai dung dinh dang
        }
        if (!ValidationUtil.isValidPhone(value)) {
            throw new ValidationException(field + " khong dung dinh dang so dien thoai Viet Nam");
        }
    }

    public static void requirePositive(String field, Integer value) {
        if (value == null || value <= 0) {
            throw new ValidationException(field + " phai la so nguyen duong");
        }
    }

    public static void requireMinLength(String field, String value, int min) {
        if (value == null || value.length() < min) {
            throw new ValidationException(field + " phai co it nhat " + min + " ky tu");
        }
    }
}
