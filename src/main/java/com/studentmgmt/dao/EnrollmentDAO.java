package com.studentmgmt.dao;

import com.studentmgmt.model.Enrollment;
import com.studentmgmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class xử lý các thao tác CRUD cho bảng enrollment
 */
public class EnrollmentDAO {
    
    /**
     * Lấy tất cả đăng ký môn học với thông tin chi tiết
     */
    public List<Enrollment> findAll() throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = """
            SELECT e.id, e.student_id, e.course_id, e.enroll_date, e.semester, e.note,
                   s.student_code, s.full_name as student_name,
                   c.course_code, c.course_name
            FROM enrollment e
            JOIN student s ON e.student_id = s.id
            JOIN course c ON e.course_id = c.id
            ORDER BY e.enroll_date DESC, s.student_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                enrollments.add(mapResultSetToEnrollment(rs));
            }
        }
        return enrollments;
    }
    
    /**
     * Tìm đăng ký theo ID
     */
    public Enrollment findById(int id) throws SQLException {
        String sql = """
            SELECT e.id, e.student_id, e.course_id, e.enroll_date, e.semester, e.note,
                   s.student_code, s.full_name as student_name,
                   c.course_code, c.course_name
            FROM enrollment e
            JOIN student s ON e.student_id = s.id
            JOIN course c ON e.course_id = c.id
            WHERE e.id = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEnrollment(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm đăng ký theo sinh viên
     */
    public List<Enrollment> findByStudentId(int studentId) throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = """
            SELECT e.id, e.student_id, e.course_id, e.enroll_date, e.semester, e.note,
                   s.student_code, s.full_name as student_name,
                   c.course_code, c.course_name
            FROM enrollment e
            JOIN student s ON e.student_id = s.id
            JOIN course c ON e.course_id = c.id
            WHERE e.student_id = ?
            ORDER BY e.semester DESC, c.course_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapResultSetToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }
    
    /**
     * Tìm đăng ký theo học kỳ
     */
    public List<Enrollment> findBySemester(String semester) throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = """
            SELECT e.id, e.student_id, e.course_id, e.enroll_date, e.semester, e.note,
                   s.student_code, s.full_name as student_name,
                   c.course_code, c.course_name
            FROM enrollment e
            JOIN student s ON e.student_id = s.id
            JOIN course c ON e.course_id = c.id
            WHERE e.semester = ?
            ORDER BY s.student_code, c.course_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, semester);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapResultSetToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }
    
    /**
     * Tìm kiếm đăng ký theo nhiều tiêu chí
     */
    public List<Enrollment> search(int studentId, int courseId, String semester) throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT e.id, e.student_id, e.course_id, e.enroll_date, e.semester, e.note,
                   s.student_code, s.full_name as student_name,
                   c.course_code, c.course_name
            FROM enrollment e
            JOIN student s ON e.student_id = s.id
            JOIN course c ON e.course_id = c.id
            WHERE 1=1
            """);
        
        List<Object> params = new ArrayList<>();
        
        if (studentId > 0) {
            sql.append(" AND e.student_id = ?");
            params.add(studentId);
        }
        
        if (courseId > 0) {
            sql.append(" AND e.course_id = ?");
            params.add(courseId);
        }
        
        if (semester != null && !semester.trim().isEmpty()) {
            sql.append(" AND e.semester = ?");
            params.add(semester.trim());
        }
        
        sql.append(" ORDER BY e.enroll_date DESC, s.student_code");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) {
                    stmt.setString(i + 1, (String) param);
                } else if (param instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) param);
                }
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapResultSetToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }
    
    /**
     * Thêm đăng ký mới với transaction
     * Kiểm tra trùng lặp trước khi insert
     */
    public int insert(Enrollment enrollment) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction
            
            // Kiểm tra đã đăng ký chưa
            String checkSql = "SELECT COUNT(*) FROM enrollment WHERE student_id = ? AND course_id = ? AND semester = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, enrollment.getStudentId());
                checkStmt.setInt(2, enrollment.getCourseId());
                checkStmt.setString(3, enrollment.getSemester());
                
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        throw new SQLException("Sinh viên đã đăng ký môn này trong học kỳ này!");
                    }
                }
            }
            
            // Insert đăng ký mới
            String insertSql = "INSERT INTO enrollment (student_id, course_id, enroll_date, semester, note) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, enrollment.getStudentId());
                insertStmt.setInt(2, enrollment.getCourseId());
                insertStmt.setDate(3, Date.valueOf(enrollment.getEnrollDate()));
                insertStmt.setString(4, enrollment.getSemester());
                insertStmt.setString(5, enrollment.getNote());
                
                int affectedRows = insertStmt.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = insertStmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            conn.commit(); // Commit transaction
                            return generatedKeys.getInt(1);
                        }
                    }
                }
            }
            
            conn.rollback();
            return -1;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * Cập nhật đăng ký
     */
    public boolean update(Enrollment enrollment) throws SQLException {
        String sql = "UPDATE enrollment SET student_id = ?, course_id = ?, enroll_date = ?, semester = ?, note = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollment.getStudentId());
            stmt.setInt(2, enrollment.getCourseId());
            stmt.setDate(3, Date.valueOf(enrollment.getEnrollDate()));
            stmt.setString(4, enrollment.getSemester());
            stmt.setString(5, enrollment.getNote());
            stmt.setInt(6, enrollment.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa đăng ký theo ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM enrollment WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Lấy danh sách học kỳ đã có đăng ký
     */
    public List<String> getAllSemesters() throws SQLException {
        List<String> semesters = new ArrayList<>();
        String sql = "SELECT DISTINCT semester FROM enrollment ORDER BY semester DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                semesters.add(rs.getString("semester"));
            }
        }
        return semesters;
    }
    
    /**
     * Map ResultSet sang Enrollment object
     */
    private Enrollment mapResultSetToEnrollment(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(rs.getInt("id"));
        enrollment.setStudentId(rs.getInt("student_id"));
        enrollment.setCourseId(rs.getInt("course_id"));
        Date enrollDate = rs.getDate("enroll_date");
        enrollment.setEnrollDate(enrollDate != null ? enrollDate.toLocalDate() : null);
        enrollment.setSemester(rs.getString("semester"));
        enrollment.setNote(rs.getString("note"));
        enrollment.setStudentCode(rs.getString("student_code"));
        enrollment.setStudentName(rs.getString("student_name"));
        enrollment.setCourseCode(rs.getString("course_code"));
        enrollment.setCourseName(rs.getString("course_name"));
        return enrollment;
    }
}
