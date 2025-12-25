# Hệ thống Quản lý Sinh viên

Ứng dụng desktop quản lý Sinh viên - Lớp học - Môn học - Đăng ký môn, được xây dựng bằng Java Swing + JDBC + MySQL.

## Mục lục

- [Yêu cầu hệ thống](#yêu-cầu-hệ-thống)
- [Cài đặt](#cài-đặt)
- [Cấu hình Database](#cấu-hình-database)
- [Chạy ứng dụng](#chạy-ứng-dụng)
- [Build JAR](#build-jar)
- [Tài khoản mẫu](#tài-khoản-mẫu)
- [Cấu trúc dự án](#cấu-trúc-dự-án)
- [Chức năng chính](#chức-năng-chính)

## Yêu cầu hệ thống

- **Java**: JDK 17 trở lên
- **Maven**: 3.6 trở lên
- **MySQL**: 8.0 trở lên
- **RAM**: Tối thiểu 512MB
- **Hệ điều hành**: Windows/Linux/macOS

## Cài đặt

### 1. Clone hoặc tải dự án

```bash
# Clone từ repository (nếu có)
git clone <repository-url>
cd student-management

# Hoặc giải nén file zip
```

### 2. Cài đặt MySQL

Đảm bảo MySQL Server đã được cài đặt và đang chạy.

### 3. Tạo Database

```bash
# Đăng nhập MySQL
mysql -u root -p

# Chạy script tạo schema
source database/schema.sql

# Chạy script chèn dữ liệu mẫu
source database/sample_data.sql
```

Hoặc sử dụng MySQL Workbench để chạy 2 file SQL trên.

## Cấu hình Database

Chỉnh sửa file `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/student_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_password_here
db.driver=com.mysql.cj.jdbc.Driver
```

**Lưu ý**: Thay `your_password_here` bằng mật khẩu MySQL của bạn.

## Chạy ứng dụng

### Cách 1: Chạy từ IDE

1. Import dự án vào IDE (IntelliJ IDEA, Eclipse, NetBeans)
2. Chạy file `src/main/java/com/studentmgmt/App.java`

### Cách 2: Chạy bằng Maven

```bash
# Compile và chạy
mvn compile exec:java -Dexec.mainClass="com.studentmgmt.App"
```

### Cách 3: Chạy file JAR

```bash
# Build JAR trước (xem phần Build JAR)
java -jar target/student-management-1.0.0-jar-with-dependencies.jar
```

## Build JAR

```bash
# Build JAR với dependencies
mvn clean package

# File JAR sẽ được tạo tại:
# target/student-management-1.0.0-jar-with-dependencies.jar
```

### Chạy JAR

```bash
java -jar target/student-management-1.0.0-jar-with-dependencies.jar
```

## Tài khoản mẫu

| Username | Password   | Vai trò | Quyền hạn                          |
|----------|------------|---------|-------------------------------------|
| admin    | admin123   | ADMIN   | Toàn quyền (thêm, sửa, xóa)        |
| user     | user123    | USER    | Chỉ xem và đăng ký môn             |

## Cấu trúc dự án

```
student-management/
├── pom.xml                          # Maven configuration
├── README.md                        # Hướng dẫn sử dụng
├── SPEC.md                          # Tài liệu đặc tả
├── CHANGELOG.md                     # Lịch sử phát triển
├── database/
│   ├── schema.sql                   # Script tạo bảng
│   └── sample_data.sql              # Dữ liệu mẫu
└── src/
    └── main/
        ├── java/com/studentmgmt/
        │   ├── App.java             # Entry point
        │   ├── model/               # Entity classes
        │   │   ├── Student.java
        │   │   ├── ClassRoom.java
        │   │   ├── Course.java
        │   │   ├── Enrollment.java
        │   │   └── User.java
        │   ├── dao/                 # Data Access Objects
        │   │   ├── StudentDAO.java
        │   │   ├── ClassRoomDAO.java
        │   │   ├── CourseDAO.java
        │   │   ├── EnrollmentDAO.java
        │   │   ├── UserDAO.java
        │   │   └── StatisticsDAO.java
        │   ├── service/             # Business Logic
        │   │   ├── StudentService.java
        │   │   └── EnrollmentService.java
        │   ├── ui/                  # User Interface
        │   │   ├── LoginFrame.java
        │   │   ├── MainFrame.java
        │   │   ├── StudentPanel.java
        │   │   ├── ClassPanel.java
        │   │   ├── CoursePanel.java
        │   │   ├── EnrollmentPanel.java
        │   │   └── StatsPanel.java
        │   └── util/                # Utilities
        │       ├── DBConnection.java
        │       ├── Validator.java
        │       ├── HashUtil.java
        │       └── ExcelExporter.java
        └── resources/
            └── db.properties        # Database configuration
```

## Chức năng chính

### 1. Đăng nhập phân quyền
- Xác thực người dùng
- Phân quyền ADMIN/USER

### 2. Quản lý Sinh viên
- Thêm, sửa, xóa sinh viên
- Tìm kiếm theo mã SV, tên, lớp, trạng thái
- Xuất danh sách ra Excel

### 3. Quản lý Lớp học
- Thêm, sửa, xóa lớp
- Xem số sinh viên trong lớp

### 4. Quản lý Môn học
- Thêm, sửa, xóa môn học
- Quản lý số tín chỉ

### 5. Đăng ký môn học
- Đăng ký môn cho sinh viên
- Kiểm tra trùng lặp đăng ký
- Tìm kiếm theo sinh viên, môn, học kỳ

### 6. Thống kê
- Tổng quan: số SV, lớp, môn, đăng ký
- Biểu đồ sinh viên theo lớp
- Biểu đồ đăng ký theo môn

## Công nghệ sử dụng

- **Java SE 17**: Ngôn ngữ lập trình
- **Java Swing**: Giao diện đồ họa
- **JDBC**: Kết nối database
- **MySQL 8.0**: Hệ quản trị CSDL
- **Maven**: Quản lý dự án và dependencies
- **Apache POI**: Xuất file Excel
- **JFreeChart**: Vẽ biểu đồ thống kê

## Xử lý lỗi

- Validate dữ liệu đầu vào (email, phone, mã SV)
- Xử lý ngoại lệ SQL với thông báo thân thiện
- Kiểm tra kết nối database khi khởi động
- Xác nhận trước khi xóa dữ liệu

## Bảo mật

- Mật khẩu được hash bằng SHA-256
- Sử dụng PreparedStatement chống SQL Injection
- Không hardcode mật khẩu DB trong code
- Phân quyền người dùng

## Liên hệ

Nếu có vấn đề, vui lòng tạo issue hoặc liên hệ qua email.

---

© 2024 - Bài tập lớn Java - Quản lý Sinh viên


mvn package -DskipTests
java -jar target/student-management-1.0.0-jar-with-dependencies.jar