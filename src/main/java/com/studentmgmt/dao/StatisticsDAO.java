package com.studentmgmt.dao;

import com.studentmgmt.util.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO class xử lý các truy vấn thống kê
 */
public class StatisticsDAO {
    
    /**
     * Thống kê số sinh viên theo lớp
     * @return Map với key là tên lớp, value là số sinh viên
     */
    public Map<String, Integer> countStudentsByClass() throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = """
            SELECT c.code, c.name, COUNT(s.id) as student_count
            FROM class_room c
            LEFT JOIN student s ON c.id = s.class_id AND s.status = 1
            WHERE c.status = 1
            GROUP BY c.id, c.code, c.name
            ORDER BY c.code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String className = rs.getString("code") + " - " + rs.getString("name");
                int count = rs.getInt("student_count");
                result.put(className, count);
            }
        }
        return result;
    }
    
    /**
     * Thống kê số lượt đăng ký theo môn học
     * @return Map với key là tên môn, value là số lượt đăng ký
     */
    public Map<String, Integer> countEnrollmentsByCourse() throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = """
            SELECT c.course_code, c.course_name, COUNT(e.id) as enrollment_count
            FROM course c
            LEFT JOIN enrollment e ON c.id = e.course_id
            WHERE c.status = 1
            GROUP BY c.id, c.course_code, c.course_name
            ORDER BY enrollment_count DESC, c.course_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String courseName = rs.getString("course_code") + " - " + rs.getString("course_name");
                int count = rs.getInt("enrollment_count");
                result.put(courseName, count);
            }
        }
        return result;
    }
    
    /**
     * Thống kê số lượt đăng ký theo học kỳ
     * @return Map với key là học kỳ, value là số lượt đăng ký
     */
    public Map<String, Integer> countEnrollmentsBySemester() throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = """
            SELECT semester, COUNT(*) as enrollment_count
            FROM enrollment
            GROUP BY semester
            ORDER BY semester DESC
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String semester = rs.getString("semester");
                int count = rs.getInt("enrollment_count");
                result.put(semester, count);
            }
        }
        return result;
    }
    
    /**
     * Lấy tổng số sinh viên đang học
     */
    public int getTotalActiveStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM student WHERE status = 1";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * Lấy tổng số lớp đang hoạt động
     */
    public int getTotalActiveClasses() throws SQLException {
        String sql = "SELECT COUNT(*) FROM class_room WHERE status = 1";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * Lấy tổng số môn học đang hoạt động
     */
    public int getTotalActiveCourses() throws SQLException {
        String sql = "SELECT COUNT(*) FROM course WHERE status = 1";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * Lấy tổng số lượt đăng ký
     */
    public int getTotalEnrollments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollment";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
