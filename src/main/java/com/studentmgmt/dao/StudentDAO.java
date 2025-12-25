package com.studentmgmt.dao;

import com.studentmgmt.model.Student;
import com.studentmgmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class xử lý các thao tác CRUD cho bảng student
 */
public class StudentDAO {
    
    /**
     * Lấy tất cả sinh viên với thông tin lớp
     */
    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            ORDER BY s.student_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }
    
    /**
     * Tìm sinh viên theo ID
     */
    public Student findById(int id) throws SQLException {
        String sql = """
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            WHERE s.id = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm sinh viên theo mã sinh viên
     */
    public Student findByStudentCode(String studentCode) throws SQLException {
        String sql = """
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            WHERE s.student_code = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm kiếm sinh viên theo nhiều tiêu chí
     * @param keyword Từ khóa tìm theo mã SV hoặc tên
     * @param classId ID lớp (0 = tất cả)
     * @param status Trạng thái (-1 = tất cả, 0 = nghỉ học, 1 = đang học)
     */
    public List<Student> search(String keyword, int classId, int status) throws SQLException {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            WHERE 1=1
            """);
        
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (s.student_code LIKE ? OR s.full_name LIKE ?)");
            String searchPattern = "%" + keyword.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (classId > 0) {
            sql.append(" AND s.class_id = ?");
            params.add(classId);
        }
        
        if (status >= 0) {
            sql.append(" AND s.status = ?");
            params.add(status == 1);
        }
        
        sql.append(" ORDER BY s.student_code");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) {
                    stmt.setString(i + 1, (String) param);
                } else if (param instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) param);
                } else if (param instanceof Boolean) {
                    stmt.setBoolean(i + 1, (Boolean) param);
                }
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }
    
    /**
     * Thêm sinh viên mới
     */
    public int insert(Student student) throws SQLException {
        String sql = """
            INSERT INTO student (student_code, full_name, gender, dob, phone, email, status, class_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, student.getStudentCode());
            stmt.setString(2, student.getFullName());
            stmt.setString(3, student.getGender());
            stmt.setDate(4, student.getDob() != null ? Date.valueOf(student.getDob()) : null);
            stmt.setString(5, student.getPhone());
            stmt.setString(6, student.getEmail());
            stmt.setBoolean(7, student.isStatus());
            stmt.setInt(8, student.getClassId());
            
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
     * Cập nhật sinh viên
     */
    public boolean update(Student student) throws SQLException {
        String sql = """
            UPDATE student SET student_code = ?, full_name = ?, gender = ?, dob = ?, 
                   phone = ?, email = ?, status = ?, class_id = ?
            WHERE id = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, student.getStudentCode());
            stmt.setString(2, student.getFullName());
            stmt.setString(3, student.getGender());
            stmt.setDate(4, student.getDob() != null ? Date.valueOf(student.getDob()) : null);
            stmt.setString(5, student.getPhone());
            stmt.setString(6, student.getEmail());
            stmt.setBoolean(7, student.isStatus());
            stmt.setInt(8, student.getClassId());
            stmt.setInt(9, student.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa sinh viên theo ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM student WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Kiểm tra mã sinh viên đã tồn tại chưa
     */
    public boolean isStudentCodeExists(String studentCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student WHERE student_code = ? AND id != ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentCode);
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
     * Lấy sinh viên theo lớp
     */
    public List<Student> findByClassId(int classId) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            WHERE s.class_id = ?
            ORDER BY s.student_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }
    
    /**
     * Lấy danh sách sinh viên chưa có tài khoản
     */
    public List<Student> findStudentsWithoutAccount() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT s.id, s.student_code, s.full_name, s.gender, s.dob, s.phone, s.email, 
                   s.status, s.class_id, c.name as class_name
            FROM student s
            LEFT JOIN class_room c ON s.class_id = c.id
            WHERE s.status = true 
              AND s.id NOT IN (SELECT student_id FROM user_account WHERE student_id IS NOT NULL)
            ORDER BY s.student_code
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }
    
    /**
     * Map ResultSet sang Student object
     */
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setStudentCode(rs.getString("student_code"));
        student.setFullName(rs.getString("full_name"));
        student.setGender(rs.getString("gender"));
        Date dob = rs.getDate("dob");
        student.setDob(dob != null ? dob.toLocalDate() : null);
        student.setPhone(rs.getString("phone"));
        student.setEmail(rs.getString("email"));
        student.setStatus(rs.getBoolean("status"));
        student.setClassId(rs.getInt("class_id"));
        student.setClassName(rs.getString("class_name"));
        return student;
    }
}
