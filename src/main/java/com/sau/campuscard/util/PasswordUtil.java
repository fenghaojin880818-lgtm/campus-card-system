package com.sau.campuscard.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** 密码以 SHA-256 十六进制摘要存储，数据库中不保存明文。 */
public final class PasswordUtil {
    private PasswordUtil() {}
    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((plain == null ? "" : plain).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("密码哈希失败", e);
        }
    }
    public static boolean matches(String plain, String hash) {
        return hash != null && hash.equalsIgnoreCase(hash(plain));
    }
}
