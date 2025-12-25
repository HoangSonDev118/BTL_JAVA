-- =====================================================
-- Script tạo cơ sở dữ liệu cho Hệ thống Quản lý Sinh viên
-- Database: MySQL 8.0+
-- Encoding: UTF-8
-- =====================================================

-- Tạo database
CREATE DATABASE IF NOT EXISTS student_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE student_management;

-- =====================================================
-- Bảng 1: class_room - Quản lý lớp học
-- =====================================================
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS class_room;
DROP TABLE IF EXISTS user_account;

CREATE TABLE class_room (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT 'Mã lớp',
    name VARCHAR(100) NOT NULL COMMENT 'Tên lớp',
    department VARCHAR(100) COMMENT 'Khoa/Bộ môn',
    status BOOLEAN DEFAULT TRUE COMMENT 'Trạng thái: 1=Hoạt động, 0=Ngừng',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_class_code (code),
    INDEX idx_class_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng quản lý lớp học';

-- =====================================================
-- Bảng 2: student - Quản lý sinh viên
-- =====================================================
CREATE TABLE student (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE COMMENT 'Mã sinh viên',
    full_name VARCHAR(100) NOT NULL COMMENT 'Họ và tên',
    gender VARCHAR(10) COMMENT 'Giới tính: Nam/Nữ',
    dob DATE COMMENT 'Ngày sinh',
    phone VARCHAR(15) COMMENT 'Số điện thoại',
    email VARCHAR(100) COMMENT 'Email',
    status BOOLEAN DEFAULT TRUE COMMENT 'Trạng thái: 1=Đang học, 0=Nghỉ học',
    class_id INT NOT NULL COMMENT 'ID lớp học',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_student_code (student_code),
    INDEX idx_student_name (full_name),
    INDEX idx_student_class (class_id),
    INDEX idx_student_status (status),
    
    CONSTRAINT fk_student_class 
        FOREIGN KEY (class_id) REFERENCES class_room(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng quản lý sinh viên';

-- =====================================================
-- Bảng 3: course - Quản lý môn học
-- =====================================================
CREATE TABLE course (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE COMMENT 'Mã môn học',
    course_name VARCHAR(150) NOT NULL COMMENT 'Tên môn học',
    credits INT NOT NULL DEFAULT 3 COMMENT 'Số tín chỉ (1-10)',
    status BOOLEAN DEFAULT TRUE COMMENT 'Trạng thái: 1=Hoạt động, 0=Ngừng',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_course_code (course_code),
    INDEX idx_course_status (status),
    
    CONSTRAINT chk_credits CHECK (credits >= 1 AND credits <= 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng quản lý môn học';

-- =====================================================
-- Bảng 4: enrollment - Quản lý đăng ký môn học
-- =====================================================
CREATE TABLE enrollment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL COMMENT 'ID sinh viên',
    course_id INT NOT NULL COMMENT 'ID môn học',
    enroll_date DATE NOT NULL COMMENT 'Ngày đăng ký',
    semester VARCHAR(20) NOT NULL COMMENT 'Học kỳ (VD: HK1_2024-2025)',
    note VARCHAR(255) COMMENT 'Ghi chú',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_enrollment_student (student_id),
    INDEX idx_enrollment_course (course_id),
    INDEX idx_enrollment_semester (semester),
    
    -- Ràng buộc: Mỗi sinh viên chỉ đăng ký 1 môn 1 lần trong 1 học kỳ
    CONSTRAINT uk_enrollment UNIQUE (student_id, course_id, semester),
    
    CONSTRAINT fk_enrollment_student 
        FOREIGN KEY (student_id) REFERENCES student(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_enrollment_course 
        FOREIGN KEY (course_id) REFERENCES course(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng quản lý đăng ký môn học';

-- =====================================================
-- Bảng 5: user_account - Quản lý tài khoản người dùng
-- =====================================================
CREATE TABLE user_account (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Tên đăng nhập',
    password_hash VARCHAR(64) NOT NULL COMMENT 'Mật khẩu đã hash (SHA-256)',
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER' COMMENT 'Vai trò',
    status BOOLEAN DEFAULT TRUE COMMENT 'Trạng thái: 1=Hoạt động, 0=Khóa',
    student_id INT NULL COMMENT 'ID sinh viên liên kết (nếu có)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_user_username (username),
    INDEX idx_user_role (role),
    INDEX idx_user_status (status),
    INDEX idx_user_student (student_id),
    
    CONSTRAINT fk_user_student 
        FOREIGN KEY (student_id) REFERENCES student(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Bảng quản lý tài khoản người dùng';

-- =====================================================
-- Hoàn tất tạo schema
-- =====================================================
SELECT 'Schema created successfully!' AS Status;
