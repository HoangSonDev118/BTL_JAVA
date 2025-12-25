package com.studentmgmt.model;

/**
 * Model đại diện cho Môn học
 */
public class Course {
    private int id;
    private String courseCode;
    private String courseName;
    private int credits;
    private boolean status;

    public Course() {
    }

    public Course(int id, String courseCode, String courseName, int credits, boolean status) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.status = status;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credits + " tín chỉ)";
    }
}
