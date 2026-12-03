package com.library.util;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt, cost 12. Mat khau chi luu dang hash, khong bao gio luu plain text. */
public final class PasswordUtil {

    private static final int COST = 12;

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Mat khau khong duoc null");
        }
        return BCrypt.hashpw(raw, BCrypt.gensalt(COST));
    }

    public static boolean check(String raw, String hash) {
        if (raw == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            // jBCrypt 0.4 chi ho tro $2a$ (va $2y$ o mot so ban), no se nem
            // "Invalid salt revision" voi hash $2b$ — vi du hash seed cu
            // (Python bcrypt tao $2b$). $2a$/$2b$/$2y$ chi khac nhau o viec
            // sua loi wrap-around, khong khac ve cach kiem tra, nen doi
            // prefix ve $2a$ truoc khi check. Loi nay lam toan bo tai khoan
            // seed (admin/librarian/reader) khong dang nhap duoc du mat
            // khau dung, trong khi tai khoan dang ky moi (hash $2a$ do
            // Java tao) van dang nhap binh thuong — phat hien 02/12/2026.
            String normalized = hash.trim();
            if (normalized.startsWith("$2b$") || normalized.startsWith("$2y$")) {
                normalized = "$2a$" + normalized.substring(4);
            }
            return BCrypt.checkpw(raw, normalized);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
