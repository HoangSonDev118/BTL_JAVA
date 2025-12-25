package com.studentmgmt.util;

import java.util.regex.Pattern;

/**
 * Utility class để validate dữ liệu đầu vào
 */
public class Validator {
    
    // Pattern cho email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    
    // Pattern cho số điện thoại (10-11 số)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[0-9]{10,11}$"
    );
    
    // Pattern cho mã sinh viên (chữ và số, 5-20 ký tự)
    private static final Pattern STUDENT_CODE_PATTERN = Pattern.compile(
        "^[A-Za-z0-9]{5,20}$"
    );
    
    /**
     * Kiểm tra chuỗi có rỗng hoặc null không
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Kiểm tra chuỗi không rỗng
     */
    public static boolean isNotEmpty(String str) {
        return !isNullOrEmpty(str);
    }
    
    /**
     * Validate email
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Validate số điện thoại
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }
    
    /**
     * Validate mã sinh viên
     */
    public static boolean isValidStudentCode(String code) {
        if (isNullOrEmpty(code)) {
            return false;
        }
        return STUDENT_CODE_PATTERN.matcher(code.trim()).matches();
    }
    
    /**
     * Validate số nguyên dương
     */
    public static boolean isPositiveInteger(String str) {
        if (isNullOrEmpty(str)) {
            return false;
        }
        try {
            int value = Integer.parseInt(str.trim());
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validate độ dài chuỗi
     */
    public static boolean isValidLength(String str, int minLength, int maxLength) {
        if (str == null) {
            return minLength == 0;
        }
        int length = str.trim().length();
        return length >= minLength && length <= maxLength;
    }
    
    /**
     * Validate tín chỉ (1-10)
     */
    public static boolean isValidCredits(int credits) {
        return credits >= 1 && credits <= 10;
    }
    
    /**
     * Validate học kỳ (format: HK1_2023-2024)
     */
    public static boolean isValidSemester(String semester) {
        if (isNullOrEmpty(semester)) {
            return false;
        }
        return semester.matches("^HK[1-3]_\\d{4}-\\d{4}$");
    }
}
