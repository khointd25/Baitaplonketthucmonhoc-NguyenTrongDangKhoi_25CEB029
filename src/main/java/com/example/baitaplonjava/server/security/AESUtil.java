package com.example.baitaplonjava.server.security;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Tiện ích mã hoá và giải mã dữ liệu nhạy cảm sử dụng thuật toán AES
 */
public class AESUtil {
    private static final String ALGORITHM = "AES";
    
    // Khóa bí mật 16 byte (128-bit) dùng cho mã hóa AES cơ bản
    private static final byte[] KEY_BYTES = "AgFinanceKey2026".getBytes(StandardCharsets.UTF_8);

    /**
     * Mã hoá chuỗi plain text sang chuỗi Base64 đã mã hoá AES
     */
    public static String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        try {
            SecretKeySpec secretKey = new SecretKeySpec(KEY_BYTES, ALGORITHM);
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            System.err.println("[AESUtil] Lỗi mã hóa: " + e.getMessage());
            return plainText; // Fallback trả về nguyên bản nếu lỗi
        }
    }

    /**
     * Giải mã chuỗi Base64 đã mã hoá AES về plain text
     */
    public static String decrypt(String encryptedText) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return encryptedText;
        }
        try {
            SecretKeySpec secretKey = new SecretKeySpec(KEY_BYTES, ALGORITHM);
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            // Có thể dữ liệu cũ chưa được mã hoá
            return encryptedText; 
        }
    }
}
