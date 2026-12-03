package com.library.exception;

/** Ngoai le xac thuc / phan quyen (chua dang nhap, sai mat khau, khong du quyen). */
public class UnauthorizedException extends AppException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
