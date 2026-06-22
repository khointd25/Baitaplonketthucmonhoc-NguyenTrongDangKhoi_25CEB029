package com.example.baitaplonjava.server.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Tiện ích băm mật khẩu bảo mật sử dụng SHA-256 kết hợp Salt
 */
public class PasswordUtil {

    /**
     * Tạo chuỗi Salt ngẫu nhiên Base64
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Băm mật khẩu bằng SHA-256 kèm theo Salt
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String saltedPassword = password + salt;
            byte[] hashBytes = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            
            // Chuyển đổi mảng byte sang chuỗi Hex
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi băm mật khẩu: " + e.getMessage(), e);
        }
    }

    /**
     * Kiểm tra mật khẩu người dùng nhập khớp với mã băm trong CSDL hay không
     */
    public static boolean verifyPassword(String inputPassword, String storedHash, String storedSalt) {
        String hash = hashPassword(inputPassword, storedSalt);
        return hash.equalsIgnoreCase(storedHash);
    }
}
