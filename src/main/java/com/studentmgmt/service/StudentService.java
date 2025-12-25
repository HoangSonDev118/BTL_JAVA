package com.studentmgmt.service;

import com.studentmgmt.dao.ClassRoomDAO;
import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.model.Student;
import com.studentmgmt.util.Validator;

import java.sql.SQLException;
import java.util.List;

/**
 * Service class xử lý business logic cho Student
 * Validate dữ liệu trước khi gọi DAO
 */
public class StudentService {
    
    private final StudentDAO studentDAO;
    private final ClassRoomDAO classRoomDAO;
    
    public StudentService() {
        this.studentDAO = new StudentDAO();
        this.classRoomDAO = new ClassRoomDAO();
    }
    
    /**
     * Lấy tất cả sinh viên
     */
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }
    
    /**
     * Tìm sinh viên theo ID
     */
    public Student getStudentById(int id) throws SQLException {
        return studentDAO.findById(id);
    }
    
    /**
     * Tìm kiếm sinh viên theo nhiều tiêu chí
     */
    public List<Student> searchStudents(String keyword, int classId, int status) throws SQLException {
        return studentDAO.search(keyword, classId, status);
    }
    
    /**
     * Thêm sinh viên mới
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    public int addStudent(Student student) throws SQLException, IllegalArgumentException {
        validateStudent(student, true);
        return studentDAO.insert(student);
    }
    
    /**
     * Cập nhật sinh viên
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    public boolean updateStudent(Student student) throws SQLException, IllegalArgumentException {
        if (student.getId() <= 0) {
            throw new IllegalArgumentException("ID sinh viên không hợp lệ!");
        }
        validateStudent(student, false);
        return studentDAO.update(student);
    }
    
    /**
     * Xóa sinh viên
     */
    public boolean deleteStudent(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID sinh viên không hợp lệ!");
        }
        return studentDAO.delete(id);
    }
    
    /**
     * Validate dữ liệu sinh viên
     * @param student Sinh viên cần validate
     * @param isNew true nếu là thêm mới, false nếu là cập nhật
     */
    private void validateStudent(Student student, boolean isNew) throws SQLException, IllegalArgumentException {
        // Validate mã sinh viên
        if (Validator.isNullOrEmpty(student.getStudentCode())) {
            throw new IllegalArgumentException("Mã sinh viên không được để trống!");
        }
        if (!Validator.isValidStudentCode(student.getStudentCode())) {
            throw new IllegalArgumentException("Mã sinh viên phải từ 5-20 ký tự, chỉ gồm chữ và số!");
        }
        
        // Kiểm tra mã sinh viên trùng
        int excludeId = isNew ? 0 : student.getId();
        if (studentDAO.isStudentCodeExists(student.getStudentCode(), excludeId)) {
            throw new IllegalArgumentException("Mã sinh viên đã tồn tại trong hệ thống!");
        }
        
        // Validate họ tên
        if (Validator.isNullOrEmpty(student.getFullName())) {
            throw new IllegalArgumentException("Họ và tên không được để trống!");
        }
        if (!Validator.isValidLength(student.getFullName(), 2, 100)) {
            throw new IllegalArgumentException("Họ và tên phải từ 2-100 ký tự!");
        }
        
        // Validate giới tính
        if (Validator.isNullOrEmpty(student.getGender())) {
            throw new IllegalArgumentException("Vui lòng chọn giới tính!");
        }
        
        // Validate ngày sinh
        if (student.getDob() == null) {
            throw new IllegalArgumentException("Ngày sinh không được để trống!");
        }
        
        // Validate số điện thoại
        if (Validator.isNotEmpty(student.getPhone()) && !Validator.isValidPhone(student.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại phải có 10-11 chữ số!");
        }
        
        // Validate email
        if (Validator.isNotEmpty(student.getEmail()) && !Validator.isValidEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email không đúng định dạng!");
        }
        
        // Validate lớp
        if (student.getClassId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn lớp!");
        }
        if (classRoomDAO.findById(student.getClassId()) == null) {
            throw new IllegalArgumentException("Lớp không tồn tại trong hệ thống!");
        }
    }
}
