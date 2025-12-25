package com.studentmgmt.dao;

import com.studentmgmt.model.ClassRoom;
import com.studentmgmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class xử lý các thao tác CRUD cho bảng class_room
 */
public class ClassRoomDAO {
    
    /**
     * Lấy tất cả lớp học
     */
    public List<ClassRoom> findAll() throws SQLException {
        List<ClassRoom> classRooms = new ArrayList<>();
        String sql = "SELECT id, code, name, department, status FROM class_room ORDER BY code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                classRooms.add(mapResultSetToClassRoom(rs));
            }
        }
        return classRooms;
    }
    
    /**
     * Lấy tất cả lớp học đang hoạt động
     */
    public List<ClassRoom> findAllActive() throws SQLException {
        List<ClassRoom> classRooms = new ArrayList<>();
        String sql = "SELECT id, code, name, department, status FROM class_room WHERE status = 1 ORDER BY code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                classRooms.add(mapResultSetToClassRoom(rs));
            }
        }
        return classRooms;
    }
    
    /**
     * Tìm lớp học theo ID
     */
    public ClassRoom findById(int id) throws SQLException {
        String sql = "SELECT id, code, name, department, status FROM class_room WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClassRoom(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Tìm lớp học theo mã
     */
    public ClassRoom findByCode(String code) throws SQLException {
        String sql = "SELECT id, code, name, department, status FROM class_room WHERE code = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClassRoom(rs);
                }
            }
        }
        return null;
    }
    
    /**
     * Thêm lớp học mới
     */
    public int insert(ClassRoom classRoom) throws SQLException {
        String sql = "INSERT INTO class_room (code, name, department, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, classRoom.getCode());
            stmt.setString(2, classRoom.getName());
            stmt.setString(3, classRoom.getDepartment());
            stmt.setBoolean(4, classRoom.isStatus());
            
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
     * Cập nhật lớp học
     */
    public boolean update(ClassRoom classRoom) throws SQLException {
        String sql = "UPDATE class_room SET code = ?, name = ?, department = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, classRoom.getCode());
            stmt.setString(2, classRoom.getName());
            stmt.setString(3, classRoom.getDepartment());
            stmt.setBoolean(4, classRoom.isStatus());
            stmt.setInt(5, classRoom.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Xóa lớp học theo ID
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM class_room WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Kiểm tra mã lớp đã tồn tại chưa (trừ ID hiện tại)
     */
    public boolean isCodeExists(String code, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM class_room WHERE code = ? AND id != ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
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
     * Đếm số sinh viên trong lớp
     */
    public int countStudentsInClass(int classId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student WHERE class_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, classId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
    
    /**
     * Map ResultSet sang ClassRoom object
     */
    private ClassRoom mapResultSetToClassRoom(ResultSet rs) throws SQLException {
        ClassRoom classRoom = new ClassRoom();
        classRoom.setId(rs.getInt("id"));
        classRoom.setCode(rs.getString("code"));
        classRoom.setName(rs.getString("name"));
        classRoom.setDepartment(rs.getString("department"));
        classRoom.setStatus(rs.getBoolean("status"));
        return classRoom;
    }
}
