package com.library.dao;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Hỗ trợ dùng chung cho các integration test DAO.
 *
 * <p>Cách chạy:
 * <ul>
 *   <li>Đặt biến môi trường trỏ tới MySQL test (khuyến nghị là DB test riêng,
 *       không phải DB production):
 *       {@code TEST_DB_HOST} (mặc định {@code localhost}),
 *       {@code TEST_DB_PORT} (mặc định {@code 3306}),
 *       {@code TEST_DB_NAME} (mặc định {@code library_db}),
 *       {@code TEST_DB_USER} (mặc định {@code library_app}),
 *       {@code TEST_DB_PASSWORD} (bắt buộc đặt — không có mật khẩu mặc định).</li>
 *   <li>Vì các DAO gọi {@code DbUtil.getConnection()} (đọc biến môi trường
 *       {@code DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD} theo CONTRACT mục 2),
 *       khi chạy test phải đặt cả 2 bộ biến trỏ cùng một DB test, vd:
 *       <pre>DB_HOST=localhost DB_NAME=library_db TEST_DB_HOST=localhost TEST_DB_NAME=library_db ... mvn -B test</pre></li>
 *   <li>Nếu không kết nối được MySQL test, test sẽ được BỎ QUA (skip) chứ
 *       không fail — xem {@link #assumeDatabaseAvailable()}.</li>
 * </ul>
 *
 * <p>Testcontainers: CONTRACT mục 10 liệt kê {@code org.testcontainers:mysql}
 * là dependency test optional. Môi trường viết test này không có Docker nên
 * không dùng Testcontainers được; khi máy chạy test đã có Docker, có thể bổ
 * sung một base class dùng {@code MySQLContainer} và chạy schema/seed trước
 * mỗi class test. Xem {@code docs/TEST_REPORT.md} (giới hạn đã biết).
 */
public final class DatabaseTestSupport {

    private DatabaseTestSupport() {
    }

    public static String env(String name, String def) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? def : value;
    }

    public static String jdbcUrl() {
        return "jdbc:mysql://" + env("TEST_DB_HOST", "localhost")
                + ":" + env("TEST_DB_PORT", "3306")
                + "/" + env("TEST_DB_NAME", "library_db")
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /** Kết nối JDBC trực tiếp, chỉ dùng để dựng/dọn fixture và kiểm chứng. */
    public static Connection getTestConnection() throws SQLException {
        DriverManager.setLoginTimeout(3);
        return DriverManager.getConnection(
                jdbcUrl(), env("TEST_DB_USER", "library_app"), env("TEST_DB_PASSWORD", ""));
    }

    /** True khi kết nối được MySQL test. */
    public static boolean isDatabaseAvailable() {
        try (Connection conn = getTestConnection()) {
            return conn != null && conn.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Bỏ qua test (JUnit assumption failed → reported là skipped) khi không có
     * MySQL test. Gọi ở đầu mỗi {@code @BeforeEach} của DAO test.
     */
    public static void assumeDatabaseAvailable() {
        assumeTrue(isDatabaseAvailable(),
                "Bỏ qua integration test: không kết nối được MySQL test tại " + jdbcUrl()
                        + " — đặt TEST_DB_* (xem DatabaseTestSupport) rồi chạy lại. "
                        + "Đây là skip có chủ đích, không phải pass.");
    }

    /** Chạy một câu SQL DML/DDL với tham số (dùng cho fixture/cleanup). */
    public static void executeSql(String sql, Object... params) throws SQLException {
        try (Connection conn = getTestConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            ps.executeUpdate();
        }
    }

    /** Đếm số dòng của một câu SELECT COUNT(*) / SELECT ... (trả về cột đầu tiên). */
    public static int queryInt(String sql, Object... params) throws SQLException {
        try (Connection conn = getTestConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
