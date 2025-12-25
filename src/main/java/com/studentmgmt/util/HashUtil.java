package com.studentmgmt.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class để hash mật khẩu sử dụng SHA-256
 */
public class HashUtil {
    
    /**
     * Hash mật khẩu sử dụng SHA-256
     * @param password Mật khẩu gốc
     * @return Chuỗi hash hex
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được rỗng");
        }
        
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Lỗi hash mật khẩu: " + e.getMessage(), e);
        }
    }
    
    /**
     * Chuyển đổi byte array sang chuỗi hex
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    /**
     * Kiểm tra mật khẩu có khớp với hash không
     * @param password Mật khẩu cần kiểm tra
     * @param hash Hash đã lưu
     * @return true nếu khớp
     */
    public static boolean verifyPassword(String password, String hash) {
        if (password == null || hash == null) {
            return false;
        }
        String hashedPassword = hashPassword(password);
        return hashedPassword.equalsIgnoreCase(hash);
    }
}
