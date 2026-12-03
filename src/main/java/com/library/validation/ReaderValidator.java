package com.library.validation;

import com.library.exception.ValidationException;
import com.library.model.Reader;

/** Validation server-side cho doc gia. */
public final class ReaderValidator {

    private ReaderValidator() {
    }

    public static void validate(Reader reader) {
        if (reader == null) {
            throw new ValidationException("Thong tin doc gia khong duoc rong");
        }
        Validator.requireNonBlank("Ho ten", reader.getFullName());
        Validator.requireEmail("Email", reader.getEmail());
        Validator.requirePhone("So dien thoai", reader.getPhone());
        if (reader.getDateOfBirth() != null && reader.getDateOfBirth().isAfter(java.time.LocalDate.now())) {
            throw new ValidationException("Ngay sinh khong duoc lon hon ngay hien tai");
        }
    }
}
