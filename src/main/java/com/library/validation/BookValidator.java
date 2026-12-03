package com.library.validation;

import com.library.model.Book;
import com.library.util.ValidationUtil;

/** Validation server-side cho sach. */
public final class BookValidator {

    private BookValidator() {
    }

    public static void validate(Book book) {
        if (book == null) {
            throw new com.library.exception.ValidationException("Thong tin sach khong duoc rong");
        }
        Validator.requireNonBlank("ISBN", book.getIsbn());
        if (!ValidationUtil.isValidIsbn(book.getIsbn())) {
            throw new com.library.exception.ValidationException("ISBN khong hop le (ISBN-10 hoac ISBN-13)");
        }
        Validator.requireNonBlank("Tieu de", book.getTitle());
        if (book.getPublishedYear() != null
                && (book.getPublishedYear() < 1000 || book.getPublishedYear() > java.time.Year.now().getValue() + 1)) {
            throw new com.library.exception.ValidationException("Nam xuat ban khong hop le");
        }
        if (book.getPages() != null && book.getPages() <= 0) {
            throw new com.library.exception.ValidationException("So trang phai lon hon 0");
        }
        if (book.getTotalCopies() < 0 || book.getAvailableCopies() < 0) {
            throw new com.library.exception.ValidationException("So luong ban sao khong duoc am");
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            throw new com.library.exception.ValidationException("So ban sao kha dung khong duoc lon hon tong so ban sao");
        }
    }
}
