package com.library.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit test cho {@link PasswordUtil} — theo CONTRACT mục 7:
 * BCrypt, cost 12; {@code hash(raw)} / {@code check(raw, hash)}.
 *
 * <p>Không test mật khẩu seed trong {@code database/seed.sql} ở đây vì giá trị
 * hash/mật khẩu tương ứng chỉ kiểm chứng được khi chạy thật với BCrypt.
 * Xem {@code docs/TEST_REPORT.md}.
 */
@DisplayName("PasswordUtil — BCrypt hash/check")
class PasswordUtilTest {

    @Test
    @DisplayName("hash() trả về chuỗi BCrypt cost 12, dài 60 ký tự, không chứa mật khẩu gốc")
    void hashReturnsBcryptCost12Hash() {
        String hash = PasswordUtil.hash("Admin@123");

        assertNotNull(hash, "hash không được null");
        assertEquals(60, hash.length(), "BCrypt hash phải dài 60 ký tự");
        assertTrue(hash.startsWith("$2a$12$") || hash.startsWith("$2b$12$"),
                "hash phải có prefix cost 12, thực tế: " + hash);
        assertFalse(hash.contains("Admin@123"), "hash không được chứa mật khẩu gốc");
        assertNotEquals("Admin@123", hash);
    }

    @Test
    @DisplayName("hash() dùng salt ngẫu nhiên: cùng mật khẩu cho 2 hash khác nhau")
    void hashUsesRandomSalt() {
        String first = PasswordUtil.hash("Reader@123");
        String second = PasswordUtil.hash("Reader@123");

        assertNotEquals(first, second, "2 lần hash cùng mật khẩu phải khác nhau do salt");
        assertTrue(PasswordUtil.check("Reader@123", first));
        assertTrue(PasswordUtil.check("Reader@123", second));
    }

    @Test
    @DisplayName("check() trả true với đúng mật khẩu")
    void checkAcceptsCorrectPassword() {
        String hash = PasswordUtil.hash("Lib@123");

        assertTrue(PasswordUtil.check("Lib@123", hash));
    }

    @Test
    @DisplayName("check() trả false với sai mật khẩu")
    void checkRejectsWrongPassword() {
        String hash = PasswordUtil.hash("Lib@123");

        assertFalse(PasswordUtil.check("Lib@124", hash));
        assertFalse(PasswordUtil.check("lib@123", hash), "BCrypt phân biệt hoa/thường");
        assertFalse(PasswordUtil.check("", hash));
        assertFalse(PasswordUtil.check("Lib@123 ", hash), "khoảng trắng thừa cũng phải fail");
    }

    @Test
    @DisplayName("check() chấp nhận hash $2b$ cũ (seed trước 02/12/2026): jBCrypt 0.4 chỉ hỗ trợ $2a$")
    void checkAcceptsLegacy2bHash() {
        // Hash $2b$10$ của Admin@123 trong seed.sql cũ — Python bcrypt tạo ra,
        // jBCrypt 0.4 ném "Invalid salt revision" nếu không chuẩn hoá về $2a$.
        // Tài khoản đăng ký mới (hash $2a$ do Java tạo) vẫn login được, còn
        // toàn bộ tài khoản seed thì không — lỗi này làm demo local thất bại.
        assertTrue(PasswordUtil.check("Admin@123",
                "$2b$10$JYb0fnY1tmSAVVOi8ogX..KIpLltjB9Upa/yKhfJ0cqfOOMREyZC."));
        assertFalse(PasswordUtil.check("Admin@124",
                "$2b$10$JYb0fnY1tmSAVVOi8ogX..KIpLltjB9Upa/yKhfJ0cqfOOMREyZC."));
    }

    @Test
    @DisplayName("check() trả false khi hash không phải BCrypt hợp lệ")
    void checkRejectsInvalidHash() {
        assertFalse(PasswordUtil.check("Admin@123", "khong-phai-bcrypt"));
        assertFalse(PasswordUtil.check("Admin@123", ""));
    }
}
