package com.studentmgmt.model;

import java.time.LocalDate;

/**
 * Model đại diện cho Sinh viên
 */
public class Student {
    private int id;
    private String studentCode;
    private String fullName;
    private String gender;
    private LocalDate dob;
    private String phone;
    private String email;
    private boolean status;
    private int classId;
    
    // Thông tin bổ sung từ join
    private String className;

    public Student() {
    }

    public Student(int id, String studentCode, String fullName, String gender, 
                   LocalDate dob, String phone, String email, boolean status, int classId) {
        this.id = id;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.gender = gender;
        this.dob = dob;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.classId = classId;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    @Override
    public String toString() {
        return studentCode + " - " + fullName;
    }
}
