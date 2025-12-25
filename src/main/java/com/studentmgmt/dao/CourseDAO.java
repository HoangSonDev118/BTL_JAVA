package com.studentmgmt.dao;

import com.studentmgmt.model.Course;
import com.studentmgmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class xử lý các thao tác CRUD cho bảng course
 */
public class CourseDAO {
    
    /**
     * Lấy tất cả môn học
     */
    public List<Course> findAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, course_code, course_name, credits, status FROM course ORDER BY course_code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        }
        return courses;
    }
    
    /**
     * Lấy tất cả môn học đang hoạt động
     */
    public List<Course> findAllActive() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT id, course_code, course_name, credits, status FROM course WHERE status = 1 ORDER BY course_code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        }
        return courses;
    }
    
    /**
     * Tìm môn học theo ID
     */
    public Course findById(int id) throws SQLException {
        String sql = "SELECT id, course_code, course_name, credits, status FROM course WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCourse(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm môn học theo mã
     */
    public Course findByCode(String courseCode) throws SQLException {
        String sql = "SELECT id, course_code, course_name, credits, status FROM course WHERE course_code = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCourse(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Thêm môn học mới
     */
    public int insert(Course course) throws SQLException {
        String sql = "INSERT INTO course (course_code, course_name, credits, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, course.getCourseCode());
            stmt.setString(2, course.getCourseName());
            stmt.setInt(3, course.getCredits());
            stmt.setBoolean(4, course.isStatus());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }
    
    /**
     * Cập nhật môn học
     */
    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE course SET course_code = ?, course_name = ?, credits = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCourseCode());
            stmt.setString(2, course.getCourseName());
            stmt.setInt(3, course.getCredits());
            stmt.setBoolean(4, course.isStatus());
            stmt.setInt(5, course.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa môn học theo ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM course WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Kiểm tra mã môn học đã tồn tại chưa
     */
    public boolean isCourseCodeExists(String courseCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM course WHERE course_code = ? AND id != ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseCode);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    /**
     * Map ResultSet sang Course object
     */
    private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getInt("id"));
        course.setCourseCode(rs.getString("course_code"));
        course.setCourseName(rs.getString("course_name"));
        course.setCredits(rs.getInt("credits"));
        course.setStatus(rs.getBoolean("status"));
        return course;
    }
}
