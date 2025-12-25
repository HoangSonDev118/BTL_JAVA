-- =====================================================
-- Script chèn dữ liệu mẫu cho Hệ thống Quản lý Sinh viên
-- Database: MySQL 8.0+
-- Encoding: UTF-8
-- =====================================================

USE student_management;

-- =====================================================
-- 1. Dữ liệu mẫu cho bảng class_room (5 lớp)
-- =====================================================
INSERT INTO class_room (code, name, department, status) VALUES
('CNTT01', 'Công nghệ thông tin K65A', 'Khoa Công nghệ thông tin', TRUE),
('CNTT02', 'Công nghệ thông tin K65B', 'Khoa Công nghệ thông tin', TRUE),
('KTPM01', 'Kỹ thuật phần mềm K66A', 'Khoa Công nghệ thông tin', TRUE),
('HTTT01', 'Hệ thống thông tin K66A', 'Khoa Công nghệ thông tin', TRUE),
('DTVT01', 'Điện tử viễn thông K65A', 'Khoa Điện tử viễn thông', TRUE);

-- =====================================================
-- 2. Dữ liệu mẫu cho bảng student (20 sinh viên)
-- =====================================================
INSERT INTO student (student_code, full_name, gender, dob, phone, email, status, class_id) VALUES
-- Lớp CNTT01 (4 sinh viên)
('SV001', 'Nguyễn Văn An', 'Nam', '2003-01-15', '0901234567', 'an.nv@email.com', TRUE, 1),
('SV002', 'Trần Thị Bình', 'Nữ', '2003-03-20', '0902345678', 'binh.tt@email.com', TRUE, 1),
('SV003', 'Lê Hoàng Cường', 'Nam', '2003-05-10', '0903456789', 'cuong.lh@email.com', TRUE, 1),
('SV004', 'Phạm Thị Dung', 'Nữ', '2003-07-25', '0904567890', 'dung.pt@email.com', TRUE, 1),

-- Lớp CNTT02 (4 sinh viên)
('SV005', 'Hoàng Văn Em', 'Nam', '2003-02-14', '0905678901', 'em.hv@email.com', TRUE, 2),
('SV006', 'Ngô Thị Phương', 'Nữ', '2003-04-18', '0906789012', 'phuong.nt@email.com', TRUE, 2),
('SV007', 'Đỗ Minh Giang', 'Nam', '2003-06-22', '0907890123', 'giang.dm@email.com', TRUE, 2),
('SV008', 'Vũ Thị Hoa', 'Nữ', '2003-08-30', '0908901234', 'hoa.vt@email.com', TRUE, 2),

-- Lớp KTPM01 (4 sinh viên)
('SV009', 'Bùi Văn Inh', 'Nam', '2004-01-05', '0909012345', 'inh.bv@email.com', TRUE, 3),
('SV010', 'Đặng Thị Kim', 'Nữ', '2004-03-12', '0910123456', 'kim.dt@email.com', TRUE, 3),
('SV011', 'Lý Văn Long', 'Nam', '2004-05-20', '0911234567', 'long.lv@email.com', TRUE, 3),
('SV012', 'Mai Thị Mỹ', 'Nữ', '2004-07-28', '0912345678', 'my.mt@email.com', TRUE, 3),

-- Lớp HTTT01 (4 sinh viên)
('SV013', 'Trịnh Văn Nam', 'Nam', '2004-02-10', '0913456789', 'nam.tv@email.com', TRUE, 4),
('SV014', 'Cao Thị Oanh', 'Nữ', '2004-04-15', '0914567890', 'oanh.ct@email.com', TRUE, 4),
('SV015', 'Đinh Văn Phúc', 'Nam', '2004-06-25', '0915678901', 'phuc.dv@email.com', TRUE, 4),
('SV016', 'Hồ Thị Quỳnh', 'Nữ', '2004-08-08', '0916789012', 'quynh.ht@email.com', TRUE, 4),

-- Lớp DTVT01 (4 sinh viên)
('SV017', 'Phan Văn Rạng', 'Nam', '2003-01-20', '0917890123', 'rang.pv@email.com', TRUE, 5),
('SV018', 'Tô Thị Sen', 'Nữ', '2003-03-25', '0918901234', 'sen.tt@email.com', TRUE, 5),
('SV019', 'Ung Văn Tài', 'Nam', '2003-05-30', '0919012345', 'tai.uv@email.com', TRUE, 5),
('SV020', 'Võ Thị Uyên', 'Nữ', '2003-07-15', '0920123456', 'uyen.vt@email.com', FALSE, 5);

-- =====================================================
-- 3. Dữ liệu mẫu cho bảng course (5 môn học)
-- =====================================================
INSERT INTO course (course_code, course_name, credits, status) VALUES
('IT001', 'Nhập môn lập trình', 3, TRUE),
('IT002', 'Cấu trúc dữ liệu và giải thuật', 4, TRUE),
('IT003', 'Cơ sở dữ liệu', 3, TRUE),
('IT004', 'Lập trình hướng đối tượng', 4, TRUE),
('IT005', 'Phát triển ứng dụng Java', 3, TRUE);

-- =====================================================
-- 4. Dữ liệu mẫu cho bảng enrollment (10 đăng ký)
-- =====================================================
INSERT INTO enrollment (student_id, course_id, enroll_date, semester, note) VALUES
-- Sinh viên 1 đăng ký 2 môn
(1, 1, '2024-09-01', 'HK1_2024-2025', 'Đăng ký đầu năm'),
(1, 2, '2024-09-01', 'HK1_2024-2025', NULL),

-- Sinh viên 2 đăng ký 2 môn
(2, 1, '2024-09-02', 'HK1_2024-2025', NULL),
(2, 3, '2024-09-02', 'HK1_2024-2025', 'Đăng ký bổ sung'),

-- Sinh viên 3 đăng ký 1 môn
(3, 4, '2024-09-03', 'HK1_2024-2025', NULL),

-- Sinh viên 5 đăng ký 2 môn
(5, 1, '2024-09-01', 'HK1_2024-2025', NULL),
(5, 5, '2024-09-01', 'HK1_2024-2025', 'Môn chuyên ngành'),

-- Sinh viên 9 đăng ký 2 môn
(9, 2, '2024-09-05', 'HK1_2024-2025', NULL),
(9, 4, '2024-09-05', 'HK1_2024-2025', NULL),

-- Sinh viên 13 đăng ký 1 môn
(13, 3, '2024-09-06', 'HK1_2024-2025', 'Đăng ký muộn');

-- =====================================================
-- 5. Dữ liệu mẫu cho bảng user_account (2 user)
-- Mật khẩu được hash bằng SHA-256
-- admin: password = "admin123" -> hash
-- user: password = "user123" -> hash
-- =====================================================
-- Hash của "admin123": 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- Hash của "user123": 6ee4a469cd4e91053847f5d3fcb61dbcc91e8f0ef10be7748da4c4a1ba382d17

INSERT INTO user_account (username, password_hash, role, status) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', TRUE),
('user', '6ee4a469cd4e91053847f5d3fcb61dbcc91e8f0ef10be7748da4c4a1ba382d17', 'USER', TRUE);

-- =====================================================
-- Kiểm tra dữ liệu đã chèn
-- =====================================================
SELECT 'Sample data inserted successfully!' AS Status;

SELECT 'Classes:' AS Info, COUNT(*) AS Total FROM class_room;
SELECT 'Students:' AS Info, COUNT(*) AS Total FROM student;
SELECT 'Courses:' AS Info, COUNT(*) AS Total FROM course;
SELECT 'Enrollments:' AS Info, COUNT(*) AS Total FROM enrollment;
SELECT 'Users:' AS Info, COUNT(*) AS Total FROM user_account;
