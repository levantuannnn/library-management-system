package com.library.exception;

/** Lop co so cho moi ngoai le ung dung (unchecked de Service/DAO khong phai khai bao throws). */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
