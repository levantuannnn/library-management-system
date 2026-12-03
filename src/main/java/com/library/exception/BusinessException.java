package com.library.exception;

/** Ngoai le nghiep vu (vi pham quy tac kinh doanh, vd: doc gia bi khoa, vuot gioi han muon). */
public class BusinessException extends AppException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
