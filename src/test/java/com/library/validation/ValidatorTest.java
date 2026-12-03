package com.library.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.library.exception.ValidationException;
import com.library.util.ValidationUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test cho package {@code com.library.validation}.
 *
 * <p>GIẢ ĐỊNH GHI RÕ: CONTRACT mục 7 chỉ định nghĩa API của
 * {@link ValidationUtil}; chữ ký của {@code Validator} /
 * {@code BookValidator} / {@code ReaderValidator} / {@code BorrowValidator}
 * (xem {@code docs/PROJECT_ARCHITECTURE.md} mục 2) chưa được chốt trong
 * CONTRACT, nên file này kiểm thử các quy tắc validation dùng chung mà mọi
 * Validator đều phải tuân thủ (trường bắt buộc, email/ISBN/phone), thông qua
 * {@link ValidationUtil}. Khi Backend công bố API của các lớp Validator,
 * bổ sung test gọi trực tiếp các lớp đó vào file này — xem
 * {@code docs/TEST_REPORT.md} (mục TC-VAL-10..12).
 */
@DisplayName("Validator — quy tắc validation dùng chung (qua ValidationUtil)")
class ValidatorTest {

    @Test
    @DisplayName("requireNonBlank: tên trường bắt buộc — null/rỗng/khoảng trắng đều lỗi")
    void requiredFieldMustNotBeBlank() {
        assertThrows(ValidationException.class,
                () -> ValidationUtil.requireNonBlank("fullName", null));
        assertThrows(ValidationException.class,
                () -> ValidationUtil.requireNonBlank("fullName", ""));
        assertThrows(ValidationException.class,
                () -> ValidationUtil.requireNonBlank("fullName", "   "));
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("fullName", "Độc Giả 01"));
    }

    @Test
    @DisplayName("Hồ sơ độc giả hợp lệ: tên không rỗng + email + phone đều hợp lệ")
    void validReaderProfilePassesAllRules() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("fullName", "Độc Giả 01"));
        assertTrue(ValidationUtil.isValidEmail("reader1@example.com"));
        assertTrue(ValidationUtil.isValidPhone("0910000001"));
    }

    @Test
    @DisplayName("Hồ sơ độc giả sai email thì fail ở rule email (dù tên/phone đúng)")
    void readerProfileWithInvalidEmailFails() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("fullName", "Độc Giả 01"));
        assertTrue(ValidationUtil.isValidPhone("0910000001"));
        assertFalse(ValidationUtil.isValidEmail("reader1-khong-co-a-cong"));
    }

    @Test
    @DisplayName("Hồ sơ độc giả sai phone thì fail ở rule phone (dù tên/email đúng)")
    void readerProfileWithInvalidPhoneFails() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("fullName", "Độc Giả 01"));
        assertTrue(ValidationUtil.isValidEmail("reader1@example.com"));
        assertFalse(ValidationUtil.isValidPhone("123"));
    }

    @Test
    @DisplayName("Sách hợp lệ: tiêu đề không rỗng + ISBN hợp lệ")
    void validBookPassesAllRules() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("title", "Cho Tôi Xin Một Vé Đi Tuổi Thơ"));
        assertTrue(ValidationUtil.isValidIsbn("9780306406157"));
    }

    @Test
    @DisplayName("Sách thiếu tiêu đề thì fail ở rule bắt buộc (dù ISBN đúng)")
    void bookWithBlankTitleFails() {
        assertThrows(ValidationException.class,
                () -> ValidationUtil.requireNonBlank("title", "  "));
        assertTrue(ValidationUtil.isValidIsbn("9780306406157"));
    }

    @Test
    @DisplayName("Sách sai ISBN thì fail ở rule ISBN (dù tiêu đề đúng)")
    void bookWithInvalidIsbnFails() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("title", "Mắt Biếc"));
        assertFalse(ValidationUtil.isValidIsbn("123"));
    }
}
