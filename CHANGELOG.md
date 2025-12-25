# Changelog

Tất cả các thay đổi đáng chú ý của dự án sẽ được ghi lại trong file này.

Định dạng dựa trên [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
và dự án này tuân theo [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2024-12-16

### Thêm mới
- **Đăng nhập phân quyền**
  - Xác thực người dùng với username/password
  - Hash mật khẩu SHA-256
  - Phân quyền ADMIN/USER
  - Kiểm tra kết nối database khi khởi động

- **Quản lý Sinh viên**
  - Thêm, sửa, xóa sinh viên
  - Tìm kiếm theo mã SV, tên, lớp, trạng thái
  - Sắp xếp theo cột (TableRowSorter)
  - Xuất danh sách ra file Excel (.xlsx)
  - Validate: mã SV, email, phone

- **Quản lý Lớp học**
  - Thêm, sửa, xóa lớp
  - Hiển thị số sinh viên trong lớp
  - Không cho xóa lớp có sinh viên

- **Quản lý Môn học**
  - Thêm, sửa, xóa môn học
  - Quản lý số tín chỉ (1-10)
  - Không cho xóa môn đã có đăng ký

- **Đăng ký môn học**
  - Đăng ký môn cho sinh viên theo học kỳ
  - Kiểm tra trùng lặp với transaction
  - Tìm kiếm theo sinh viên, môn, học kỳ
  - Hủy đăng ký (chỉ ADMIN)

- **Thống kê**
  - Tổng quan: số SV, lớp, môn, đăng ký
  - Thống kê sinh viên theo lớp (bảng + biểu đồ)
  - Thống kê đăng ký theo môn (bảng + biểu đồ)
  - Sử dụng JFreeChart cho biểu đồ

- **Giao diện**
  - MainFrame với JMenuBar
  - Các panel chức năng với CardLayout
  - Form nhập liệu với GridBagLayout
  - JTable với TableRowSorter
  - JComboBox cho lựa chọn
  - JOptionPane cho thông báo

- **Bảo mật**
  - PreparedStatement chống SQL Injection
  - Cấu hình DB trong file properties
  - Phân quyền người dùng

- **Tiện ích**
  - DBConnection: quản lý kết nối
  - Validator: validate dữ liệu
  - HashUtil: hash mật khẩu
  - ExcelExporter: xuất Excel

### Công nghệ
- Java SE 17
- Java Swing
- JDBC + MySQL 8.0
- Maven
- Apache POI 5.2.3
- JFreeChart 1.5.3

### Database
- 5 bảng: class_room, student, course, enrollment, user_account
- Dữ liệu mẫu: 5 lớp, 20 SV, 5 môn, 10 đăng ký, 2 user

---

## Kế hoạch phát triển

### [1.1.0] - Dự kiến
- [ ] Thêm chức năng đổi mật khẩu
- [ ] Thêm quản lý user (ADMIN)
- [ ] Thêm import sinh viên từ Excel
- [ ] Thêm in báo cáo PDF

### [1.2.0] - Dự kiến
- [ ] Thêm quản lý điểm số
- [ ] Thêm thống kê điểm theo môn
- [ ] Thêm bảng điểm sinh viên
- [ ] Thêm xếp loại học lực

---

*Ghi chú: Đây là phiên bản đầu tiên của ứng dụng, được phát triển cho bài tập lớn môn Java.*
