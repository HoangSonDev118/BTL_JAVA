package com.studentmgmt.model;

/**
 * Model đại diện cho Tài khoản người dùng
 */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String role;
    private boolean status;
    private Integer studentId;
    private String studentName;

    public User() {
    }

    public User(int id, String username, String passwordHash, String role, boolean status) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
    }
    
    public User(int id, String username, String passwordHash, String role, boolean status, Integer studentId) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.studentId = studentId;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
    
    public Integer getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    /**
     * Set password (sẽ được hash trong DAO)
     */
    public void setPassword(String password) {
        this.passwordHash = password;
    }

    /**
     * Kiểm tra xem user có phải là Admin không
     */
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
