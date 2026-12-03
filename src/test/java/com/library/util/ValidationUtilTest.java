package com.library.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.library.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit test cho {@link ValidationUtil} — theo CONTRACT mục 7:
 * {@code isValidEmail}, {@code isValidIsbn}, {@code isValidPhone},
 * {@code requireNonBlank(field, value)}.
 *
 * <p>Lưu ý về ISBN: các ISBN trong {@code database/seed.sql}
 * (vd {@code 9786041111111}) là mã giả, không thỏa chữ số kiểm tra ISBN-13,
 * nên test dùng ISBN-13 {@code 9780306406157} và ISBN-10 {@code 0306406152}
 * đã kiểm chứng chữ số kiểm tra. Test chỉ khẳng định các trường hợp sai
 * định dạng chắc chắn (quá ngắn, chứa chữ, null/rỗng); việc
 * {@code isValidIsbn} có kiểm tra chữ số kiểm tra hay chỉ kiểm tra định dạng
 * là câu hỏi mở cho Backend — xem {@code docs/TEST_REPORT.md} (mục TC-VAL-*) .
 */
@DisplayName("ValidationUtil — email / ISBN / phone / requireNonBlank")
class ValidationUtilTest {

    // ---- Email ----

    @ParameterizedTest(name = "email hợp lệ: {0}")
    @ValueSource(strings = {
            "reader1@example.com",
            "lan@library.local",
            "nguyen.van.a+tag@example.com.vn",
            "user_name-1@sub.example.org"
    })
    void validEmails(String email) {
        assertTrue(ValidationUtil.isValidEmail(email), email + " phải hợp lệ");
    }

    @ParameterizedTest(name = "email không hợp lệ: {0}")
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "khong-co-a-cong",
            "@example.com",
            "user@",
            "user@@example.com",
            "user name@example.com",
            "user@example..com"
    })
    void invalidEmails(String email) {
        assertFalse(ValidationUtil.isValidEmail(email),
                String.valueOf(email) + " phải không hợp lệ");
    }

    // ---- ISBN ----

    @Test
    @DisplayName("ISBN-13 hợp lệ (đã kiểm chứng chữ số kiểm tra): 9780306406157")
    void validIsbn13() {
        assertTrue(ValidationUtil.isValidIsbn("9780306406157"));
    }

    @Test
    @DisplayName("ISBN-10 hợp lệ (đã kiểm chứng chữ số kiểm tra): 0306406152")
    void validIsbn10() {
        assertTrue(ValidationUtil.isValidIsbn("0306406152"));
    }

    @ParameterizedTest(name = "ISBN không hợp lệ: {0}")
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "123",
            "97803064061",
            "97803064061570",
            "978030640615A",
            "ABCDEFGHIJKLM",
            "978-030-640-615"
    })
    void invalidIsbns(String isbn) {
        assertFalse(ValidationUtil.isValidIsbn(isbn),
                String.valueOf(isbn) + " phải không hợp lệ");
    }

    // ---- Phone (số Việt Nam) ----

    @ParameterizedTest(name = "phone hợp lệ: {0}")
    @ValueSource(strings = {
            "0900000001",
            "0910000001",
            "0901234567",
            "0987654321"
    })
    void validPhones(String phone) {
        assertTrue(ValidationUtil.isValidPhone(phone), phone + " phải hợp lệ");
    }

    @ParameterizedTest(name = "phone không hợp lệ: {0}")
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "123",
            "09012345",
            "090123456789",
            "09012abcde",
            "0901 234 567",
            "19001234"
    })
    void invalidPhones(String phone) {
        assertFalse(ValidationUtil.isValidPhone(phone),
                String.valueOf(phone) + " phải không hợp lệ");
    }

    // ---- requireNonBlank ----

    @Test
    @DisplayName("requireNonBlank: giá trị hợp lệ thì không ném lỗi")
    void requireNonBlankAcceptsValue() {
        assertDoesNotThrow(() -> ValidationUtil.requireNonBlank("title", "Cho Tôi Xin Một Vé Đi Tuổi Thơ"));
    }

    @ParameterizedTest(name = "requireNonBlank ném ValidationException với: [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void requireNonBlankRejectsBlank(String value) {
        assertThrows(ValidationException.class,
                () -> ValidationUtil.requireNonBlank("title", value));
    }
}
