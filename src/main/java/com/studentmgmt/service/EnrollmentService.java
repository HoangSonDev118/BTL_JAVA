package com.studentmgmt.service;

import com.studentmgmt.dao.CourseDAO;
import com.studentmgmt.dao.EnrollmentDAO;
import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.model.Enrollment;
import com.studentmgmt.util.Validator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class xử lý business logic cho Enrollment
 * Validate dữ liệu và kiểm tra ràng buộc trước khi gọi DAO
 */
public class EnrollmentService {
    
    private final EnrollmentDAO enrollmentDAO;
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    
    public EnrollmentService() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.studentDAO = new StudentDAO();
        this.courseDAO = new CourseDAO();
    }
    
    /**
     * Lấy tất cả đăng ký
     */
    public List<Enrollment> getAllEnrollments() throws SQLException {
        return enrollmentDAO.findAll();
    }
    
    /**
     * Tìm đăng ký theo ID
     */
    public Enrollment getEnrollmentById(int id) throws SQLException {
        return enrollmentDAO.findById(id);
    }
    
    /**
     * Tìm đăng ký theo sinh viên
     */
    public List<Enrollment> getEnrollmentsByStudent(int studentId) throws SQLException {
        return enrollmentDAO.findByStudentId(studentId);
    }
    
    /**
     * Tìm đăng ký theo học kỳ
     */
    public List<Enrollment> getEnrollmentsBySemester(String semester) throws SQLException {
        return enrollmentDAO.findBySemester(semester);
    }
    
    /**
     * Tìm kiếm đăng ký theo nhiều tiêu chí
     */
    public List<Enrollment> searchEnrollments(int studentId, int courseId, String semester) throws SQLException {
        return enrollmentDAO.search(studentId, courseId, semester);
    }
    
    /**
     * Lấy danh sách học kỳ
     */
    public List<String> getAllSemesters() throws SQLException {
        return enrollmentDAO.getAllSemesters();
    }
    
    /**
     * Đăng ký môn học cho sinh viên
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    public int registerCourse(Enrollment enrollment) throws SQLException, IllegalArgumentException {
        validateEnrollment(enrollment);
        
        // Set ngày đăng ký là ngày hiện tại nếu chưa có
        if (enrollment.getEnrollDate() == null) {
            enrollment.setEnrollDate(LocalDate.now());
        }
        
        return enrollmentDAO.insert(enrollment);
    }
    
    /**
     * Cập nhật đăng ký
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    public boolean updateEnrollment(Enrollment enrollment) throws SQLException, IllegalArgumentException {
        if (enrollment.getId() <= 0) {
            throw new IllegalArgumentException("ID đăng ký không hợp lệ!");
        }
        validateEnrollment(enrollment);
        return enrollmentDAO.update(enrollment);
    }
    
    /**
     * Hủy đăng ký
     */
    public boolean cancelEnrollment(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID đăng ký không hợp lệ!");
        }
        return enrollmentDAO.delete(id);
    }
    
    /**
     * Validate dữ liệu đăng ký
     */
    private void validateEnrollment(Enrollment enrollment) throws SQLException, IllegalArgumentException {
        // Validate sinh viên
        if (enrollment.getStudentId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn sinh viên!");
        }
        if (studentDAO.findById(enrollment.getStudentId()) == null) {
            throw new IllegalArgumentException("Sinh viên không tồn tại trong hệ thống!");
        }
        
        // Validate môn học
        if (enrollment.getCourseId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn môn học!");
        }
        if (courseDAO.findById(enrollment.getCourseId()) == null) {
            throw new IllegalArgumentException("Môn học không tồn tại trong hệ thống!");
        }
        
        // Validate học kỳ
        if (Validator.isNullOrEmpty(enrollment.getSemester())) {
            throw new IllegalArgumentException("Vui lòng chọn học kỳ!");
        }
    }
    
    /**
     * Tạo danh sách học kỳ mẫu
     */
    public String[] getAvailableSemesters() {
        int currentYear = LocalDate.now().getYear();
        return new String[] {
            "HK1_" + currentYear + "-" + (currentYear + 1),
            "HK2_" + currentYear + "-" + (currentYear + 1),
            "HK3_" + currentYear + "-" + (currentYear + 1),
            "HK1_" + (currentYear - 1) + "-" + currentYear,
            "HK2_" + (currentYear - 1) + "-" + currentYear,
            "HK3_" + (currentYear - 1) + "-" + currentYear
        };
    }
}
