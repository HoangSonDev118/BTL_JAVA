package com.studentmgmt.model;

/**
 * Model đại diện cho Lớp học
 */
public class ClassRoom {
    private int id;
    private String code;
    private String name;
    private String department;
    private boolean status;

    public ClassRoom() {
    }

    public ClassRoom(int id, String code, String name, String department, boolean status) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.department = department;
        this.status = status;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
