package com.library.exception;

/** Ngoai le du lieu dau vao khong hop le (validation phia server). */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
