package com.studentmgmt.dao;

import com.studentmgmt.model.User;
import com.studentmgmt.util.DBConnection;
import com.studentmgmt.util.HashUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class xử lý các thao tác CRUD cho bảng user_account
 */
public class UserDAO {
    
    /**
     * Lấy tất cả user với thông tin sinh viên
     */
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = """
            SELECT u.id, u.username, u.password_hash, u.role, u.status, u.student_id,
                   s.full_name as student_name
            FROM user_account u
            LEFT JOIN student s ON u.student_id = s.id
            ORDER BY u.username
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }
    
    /**
     * Tìm user theo ID
     */
    public User findById(int id) throws SQLException {
        String sql = """
            SELECT u.id, u.username, u.password_hash, u.role, u.status, u.student_id,
                   s.full_name as student_name
            FROM user_account u
            LEFT JOIN student s ON u.student_id = s.id
            WHERE u.id = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm user theo username
     */
    public User findByUsername(String username) throws SQLException {
        String sql = """
            SELECT u.id, u.username, u.password_hash, u.role, u.status, u.student_id,
                   s.full_name as student_name
            FROM user_account u
            LEFT JOIN student s ON u.student_id = s.id
            WHERE u.username = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Xác thực đăng nhập
     * @param username Tên đăng nhập
     * @param password Mật khẩu (chưa hash)
     * @return User nếu đăng nhập thành công, null nếu thất bại
     */
    public User authenticate(String username, String password) throws SQLException {
        User user = findByUsername(username);
        
        if (user != null && user.isStatus()) {
            if (HashUtil.verifyPassword(password, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * Thêm user mới (password sẽ được hash tự động)
     */
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO user_account (username, password_hash, role, status, student_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            // Hash password nếu chưa được hash
            String passwordHash = user.getPasswordHash();
            if (passwordHash != null && passwordHash.length() < 64) {
                passwordHash = HashUtil.hashPassword(passwordHash);
            }
            stmt.setString(2, passwordHash);
            stmt.setString(3, user.getRole());
            stmt.setBoolean(4, user.isStatus());
            if (user.getStudentId() != null) {
                stmt.setInt(5, user.getStudentId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            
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
     * Cập nhật user (không cập nhật password)
     */
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE user_account SET username = ?, role = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getRole());
            stmt.setBoolean(3, user.isStatus());
            stmt.setInt(4, user.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Cập nhật mật khẩu
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE user_account SET password_hash = ? WHERE id = ?";
        String hashedPassword = HashUtil.hashPassword(newPassword);
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hashedPassword);
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa user theo ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM user_account WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Kiểm tra username đã tồn tại chưa
     */
    public boolean isUsernameExists(String username, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_account WHERE username = ? AND id != ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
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
     * Map ResultSet sang User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getBoolean("status"));
        int studentId = rs.getInt("student_id");
        if (!rs.wasNull()) {
            user.setStudentId(studentId);
        }
        try {
            user.setStudentName(rs.getString("student_name"));
        } catch (SQLException ignored) {
            // Column may not exist in some queries
        }
        return user;
    }
}
