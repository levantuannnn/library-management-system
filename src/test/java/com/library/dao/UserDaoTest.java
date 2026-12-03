package com.library.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.library.model.User;
import com.library.util.PasswordUtil;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration test cho {@link UserDao} — theo CONTRACT mục 5
 * ({@code findByUsername}, {@code findById}, {@code findAll}, {@code insert},
 * {@code update}).
 *
 * <p>Chạy với MySQL thật (xem {@link DatabaseTestSupport}); không có DB thì
 * test bị skip. Fixture dùng role/user riêng (tên {@code TEST_ROLE_QA} /
 * {@code qa_test_user}) và được dọn trước/sau mỗi test, không phụ thuộc
 * dữ liệu seed.
 */
@DisplayName("UserDao — integration test (MySQL)")
class UserDaoTest {

    private static final String TEST_ROLE = "TEST_ROLE_QA";
    private static final String TEST_USERNAME = "qa_test_user";
    private static final String TEST_EMAIL = "qa_test_user@example.com";

    private final UserDao userDao = new UserDao();
    private int roleId;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseTestSupport.assumeDatabaseAvailable();
        cleanUp();
        DatabaseTestSupport.executeSql(
                "INSERT INTO roles (name, description) VALUES (?, ?)", TEST_ROLE, "Role tạo bởi UserDaoTest");
        roleId = DatabaseTestSupport.queryInt(
                "SELECT id FROM roles WHERE name = ?", TEST_ROLE);
        assertTrue(roleId > 0, "phải tạo được role test");
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (DatabaseTestSupport.isDatabaseAvailable()) {
            cleanUp();
        }
    }

    private void cleanUp() throws SQLException {
        DatabaseTestSupport.executeSql("DELETE FROM users WHERE username = ?", TEST_USERNAME);
        DatabaseTestSupport.executeSql("DELETE FROM roles WHERE name = ?", TEST_ROLE);
    }

    private User newTestUser() {
        User user = new User();
        user.setUsername(TEST_USERNAME);
        user.setPasswordHash(PasswordUtil.hash("Test@1234"));
        user.setFullName("Người Dùng Test QA");
        user.setEmail(TEST_EMAIL);
        user.setPhone("0900000099");
        user.setRoleId(roleId);
        user.setStatus("ACTIVE");
        return user;
    }

    @Test
    @DisplayName("insert() trả id > 0; findById() đọc lại đúng user")
    void insertAndFindById() throws SQLException {
        int id = userDao.insert(newTestUser());

        assertTrue(id > 0);
        User found = userDao.findById(id);
        assertNotNull(found);
        assertEquals(TEST_USERNAME, found.getUsername());
        assertEquals(TEST_EMAIL, found.getEmail());
        assertEquals(roleId, found.getRoleId());
        assertEquals("ACTIVE", found.getStatus());
        assertTrue(PasswordUtil.check("Test@1234", found.getPasswordHash()),
                "password_hash lưu trong DB phải check được bằng BCrypt");
    }

    @Test
    @DisplayName("findByUsername(): tìm đúng user; username lạ trả null")
    void findByUsername() throws SQLException {
        userDao.insert(newTestUser());

        User found = userDao.findByUsername(TEST_USERNAME);
        assertNotNull(found);
        assertEquals(TEST_EMAIL, found.getEmail());

        // Giả định: DAO trả null khi không tìm thấy (chuẩn DAO theo CONTRACT).
        assertNull(userDao.findByUsername("qa_khong-ton-tai"),
                "username không tồn tại phải trả null, không ném lỗi");
    }

    @Test
    @DisplayName("findAll() chứa user vừa chèn")
    void findAllContainsInsertedUser() throws SQLException {
        int id = userDao.insert(newTestUser());

        boolean contains = userDao.findAll().stream().anyMatch(u -> u.getId() == id);
        assertTrue(contains, "findAll phải chứa user vừa chèn");
    }

    @Test
    @DisplayName("update(): đổi họ tên + phone; đọc lại thấy giá trị mới")
    void updateUser() throws SQLException {
        int id = userDao.insert(newTestUser());
        User user = userDao.findById(id);
        user.setFullName("Người Dùng Test QA Đã Đổi Tên");
        user.setPhone("0911111111");

        assertTrue(userDao.update(user));
        User updated = userDao.findById(id);
        assertEquals("Người Dùng Test QA Đã Đổi Tên", updated.getFullName());
        assertEquals("0911111111", updated.getPhone());
    }

    @Test
    @DisplayName("insert() trùng username vi phạm UNIQUE — ném SQLException")
    void insertDuplicateUsernameFails() throws SQLException {
        userDao.insert(newTestUser());

        SQLException thrown = org.junit.jupiter.api.Assertions.assertThrows(
                SQLException.class, () -> userDao.insert(newTestUser()));
        assertNotNull(thrown);
    }
}
