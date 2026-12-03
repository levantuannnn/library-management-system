package com.library.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit test cho {@link DbUtil#buildJdbcUrl} — chi test viec build URL,
 * khong can ket noi DB that (khong can set bien moi truong).
 */
@DisplayName("DbUtil — build JDBC URL (local MySQL / TiDB Cloud TLS)")
class DbUtilTest {

    @Test
    @DisplayName("Mac dinh khong SSL: giu dung hanh vi cu (useSSL=false)")
    void defaultUrlHasNoSsl() {
        String url = DbUtil.buildJdbcUrl("localhost", "3306", "library_db");
        assertTrue(url.startsWith("jdbc:mysql://localhost:3306/library_db?"));
        assertTrue(url.contains("useSSL=false"));
        assertFalse(url.contains("requireSSL"));
        assertFalse(url.contains("sslMode="));
    }

    @Test
    @DisplayName("TiDB Cloud: port 4000 + SSL bat buoc")
    void tidbUrlHasRequiredSsl() {
        String url = DbUtil.buildJdbcUrl(
                "gateway01.ap-southeast-1.prod.aws.tidbcloud.com", "4000", "library_db",
                true, "");
        assertTrue(url.startsWith(
                "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/library_db?"));
        assertTrue(url.contains("useSSL=true"));
        assertTrue(url.contains("requireSSL=true"));
        assertTrue(url.contains("sslMode=REQUIRED"));
        assertTrue(url.contains("verifyServerCertificate=false"));
    }

    @Test
    @DisplayName("DB_SSL_MODE=VERIFY_IDENTITY thi bat verifyServerCertificate")
    void verifyIdentityEnablesVerification() {
        String url = DbUtil.buildJdbcUrl("example.tidbcloud.com", "4000", "library_db",
                true, "VERIFY_IDENTITY");
        assertTrue(url.contains("sslMode=VERIFY_IDENTITY"));
        assertTrue(url.contains("verifyServerCertificate=true"));
    }

    @Test
    @DisplayName("DB_SSL_MODE rong khi useSsl=true thi mac dinh REQUIRED")
    void blankSslModeDefaultsToRequired() {
        String url = DbUtil.buildJdbcUrl("example.tidbcloud.com", "4000", "library_db",
                true, "  ");
        assertTrue(url.contains("sslMode=REQUIRED"));
    }

    @Test
    @DisplayName("URL luon giu cac tham so chung (timezone, UTF-8, public key)")
    void commonParamsPreserved() {
        String url = DbUtil.buildJdbcUrl("db", "3306", "library_db", true, "");
        assertTrue(url.contains("allowPublicKeyRetrieval=true"));
        assertTrue(url.contains("serverTimezone=Asia/Ho_Chi_Minh"));
        assertTrue(url.contains("characterEncoding=UTF-8"));
    }
}
