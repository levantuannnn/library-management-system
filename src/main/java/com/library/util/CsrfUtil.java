package com.library.util;

import jakarta.servlet.http.HttpSession;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/** CSRF token: luu trong session (key "csrfToken"), form POST gui kem hidden input "_csrf". */
public final class CsrfUtil {

    public static final String SESSION_KEY = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    public static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static boolean isValid(HttpSession session, String token) {
        if (session == null || token == null || token.isBlank()) {
            return false;
        }
        Object stored = session.getAttribute(SESSION_KEY);
        if (!(stored instanceof String)) {
            return false;
        }
        return Objects.equals(stored, token);
    }
}
