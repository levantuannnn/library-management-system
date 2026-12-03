package com.library.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Tien ich ket noi CSDL. Thu tu uu tien cau hinh:
 * 1. Bien moi truong DB_HOST / DB_PORT / DB_NAME / DB_USER / DB_PASSWORD
 * 2. File db.properties trong classpath (chi placeholder)
 * 3. Gia tri mac dinh: localhost:3306/library_db, user library_app
 *
 * <p>Ho tro TiDB Cloud (MySQL-compatible, bat buoc TLS, port 4000):
 * <ul>
 *   <li>{@code DB_USE_SSL=true} — JDBC URL dung {@code useSSL=true},
 *       {@code requireSSL=true}, {@code sslMode=REQUIRED} (mac dinh) va
 *       {@code verifyServerCertificate=false}. Dat
 *       {@code DB_SSL_MODE=VERIFY_CA} hoac {@code VERIFY_IDENTITY} neu muon
 *       xac thuc chung chi may chu (khi do can them truststore).</li>
 *   <li>{@code DB_URL} — JDBC URL day du, neu co se ghi de toan bo cach
 *       build URL tu host/port/db (uu tien cao nhat). Dung khi nha cung cap
 *       DB cap san mot URL mau.</li>
 * </ul>
 * Mac dinh {@code DB_USE_SSL=false} de giu tuong thich voi MySQL local va
 * docker-compose hien tai (useSSL=false, khong doi hanh vi cu).
 */
public final class DbUtil {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB = "library_db";
    private static final String DEFAULT_USER = "library_app";

    private DbUtil() {
    }

    public static Connection getConnection() throws SQLException {
        String dbUrl = envOrProperty("DB_URL", "db.url", "");
        String user = envOrProperty("DB_USER", "db.user", DEFAULT_USER);
        String password = envOrProperty("DB_PASSWORD", "db.password", "");
        String url;
        if (!dbUrl.isBlank()) {
            // Override day du do nguoi van hanh cung cap (vd URL mau cua TiDB).
            url = dbUrl.trim();
        } else {
            String host = envOrProperty("DB_HOST", "db.host", DEFAULT_HOST);
            String port = envOrProperty("DB_PORT", "db.port", DEFAULT_PORT);
            String dbName = envOrProperty("DB_NAME", "db.name", DEFAULT_DB);
            boolean useSsl = isUseSsl();
            String sslMode = envOrProperty("DB_SSL_MODE", "db.ssl_mode", "");
            url = buildJdbcUrl(host, port, dbName, useSsl, sslMode);
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Khong tim thay MySQL JDBC driver", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Build JDBC URL tu cac thanh phan. Ham thuan (pure) de unit test duoc
     * ma khong can ket noi DB that hay set bien moi truong.
     *
     * @param host    DB host (vd {@code localhost}, host TiDB Cloud)
     * @param port    DB port (3306 cho MySQL, 4000 cho TiDB Cloud)
     * @param dbName  ten database
     * @param useSsl  true: bat TLS (TiDB Cloud bat buoc); false: giu hanh vi cu
     * @param sslMode {@code REQUIRED} (mac dinh khi useSsl), {@code VERIFY_CA},
     *                {@code VERIFY_IDENTITY}, {@code PREFERRED}; rong = mac dinh
     */
    public static String buildJdbcUrl(String host, String port, String dbName,
                                      boolean useSsl, String sslMode) {
        String base = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh"
                + "&characterEncoding=UTF-8&useUnicode=true";
        if (!useSsl) {
            return base + "&useSSL=false";
        }
        String mode = (sslMode == null || sslMode.isBlank())
                ? "REQUIRED" : sslMode.trim().toUpperCase();
        // VERIFY_CA / VERIFY_IDENTITY moi xac thuc chung chi may chu
        // (can truststore); cac mode con lai khong verify (khop cach TiDB
        // huong dan dung Connector/J voi sslMode=REQUIRED).
        boolean verify = "VERIFY_CA".equals(mode) || "VERIFY_IDENTITY".equals(mode);
        return base + "&useSSL=true&requireSSL=true&sslMode=" + mode
                + "&verifyServerCertificate=" + verify;
    }

    /** Tien ich cho test: URL mac dinh (khong SSL) tu host/port/db. */
    public static String buildJdbcUrl(String host, String port, String dbName) {
        return buildJdbcUrl(host, port, dbName, false, "");
    }

    private static boolean isUseSsl() {
        String raw = envOrProperty("DB_USE_SSL", "db.use_ssl", "false");
        return "true".equalsIgnoreCase(raw.trim())
                || "1".equals(raw.trim())
                || "yes".equalsIgnoreCase(raw.trim());
    }

    private static String envOrProperty(String envKey, String propKey, String defaultValue) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String prop = loadProperties().getProperty(propKey);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        return defaultValue;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DbUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Bo qua: dung gia tri mac dinh
        }
        return props;
    }

    public static void closeQuietly(AutoCloseable... resources) {
        if (resources == null) {
            return;
        }
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignored) {
                    // Dong lang, khong nem lai
                }
            }
        }
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
                // Bo qua
            }
        }
    }
}
