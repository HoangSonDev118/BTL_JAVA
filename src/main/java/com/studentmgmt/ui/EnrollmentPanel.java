package com.studentmgmt.ui;

import com.studentmgmt.dao.CourseDAO;
import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.model.Course;
import com.studentmgmt.model.Enrollment;
import com.studentmgmt.model.Student;
import com.studentmgmt.model.User;
import com.studentmgmt.service.EnrollmentService;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.*;
import com.studentmgmt.util.ExcelExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel quản lý đăng ký môn học - Thiết kế hiện đại
 */
public class EnrollmentPanel extends JPanel {
    
    private final User currentUser;
    private final EnrollmentService enrollmentService;
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    
    // Form components
    private JComboBox<Student> cboStudent;
    private JComboBox<Course> cboCourse;
    private JComboBox<String> cboSemester;
    private JTextField txtNote;
    private JLabel lblEnrollDate;
    
    // Search components
    private JComboBox<Student> cboSearchStudent;
    private JComboBox<Course> cboSearchCourse;
    private JComboBox<String> cboSearchSemester;
    
    // Table
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Buttons
    private RoundedButton btnRegister;
    private RoundedButton btnDelete;
    private RoundedButton btnClear;
    private RoundedButton btnSearch;
    private RoundedButton btnExport;
    
    // Current selected enrollment
    private Enrollment selectedEnrollment;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public EnrollmentPanel(User user) {
        this.currentUser = user;
        this.enrollmentService = new EnrollmentService();
        this.studentDAO = new StudentDAO();
        this.courseDAO = new CourseDAO();
        
        initComponents();
        setupLayout();
        setupEvents();
        loadComboBoxData();
        refreshData();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        // Form fields
        cboStudent = new JComboBox<>();
        cboCourse = new JComboBox<>();
        cboSemester = new JComboBox<>(enrollmentService.getAvailableSemesters());
        txtNote = new JTextField(25);
        lblEnrollDate = new JLabel(LocalDate.now().format(DATE_FORMATTER));
        
        // Search fields
        cboSearchStudent = new JComboBox<>();
        cboSearchCourse = new JComboBox<>();
        cboSearchSemester = new JComboBox<>();
        
        // Buttons
        btnRegister = RoundedButton.success("Đăng ký");
        btnDelete = RoundedButton.danger("Hủy đăng ký");
        btnClear = RoundedButton.secondary("Làm mới");
        btnSearch = RoundedButton.primary("Tìm kiếm");
        btnExport = RoundedButton.success("Xuất Excel");
        
        // Table
        String[] columns = {"ID", "Mã SV", "Tên sinh viên", "Mã môn", "Tên môn học", 
                           "Học kỳ", "Ngày ĐK", "Ghi chú"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(new TableRowSorter<>(tableModel));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(150);
        
        // Disable delete for non-admin users
        if (!currentUser.isAdmin()) {
            btnDelete.setEnabled(false);
            btnDelete.setToolTipText("Chỉ Admin mới có quyền hủy đăng ký");
        }
    }
    
    /**
     * Thiết lập layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BACKGROUND);
        
        // Left panel - Form Card
        CardPanel formCard = new CardPanel(new BorderLayout());
        formCard.setPreferredSize(new Dimension(320, 0));
        
        JLabel lblFormTitle = new JLabel("Đăng ký môn học");
        lblFormTitle.setFont(AppTheme.FONT_HEADING);
        lblFormTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblFormTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        formCard.add(lblFormTitle, BorderLayout.NORTH);
        
        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        int row = 0;
        
        // Sinh viên
        gbc.gridx = 0; gbc.gridy = row++;
        formContent.add(createLabel("Sinh viên"), gbc);
        gbc.gridy = row++;
        cboStudent.setPreferredSize(new Dimension(280, 36));
        formContent.add(cboStudent, gbc);
        
        // Môn học
        gbc.gridy = row++;
        formContent.add(createLabel("Môn học"), gbc);
        gbc.gridy = row++;
        cboCourse.setPreferredSize(new Dimension(280, 36));
        formContent.add(cboCourse, gbc);
        
        // Học kỳ
        gbc.gridy = row++;
        formContent.add(createLabel("Học kỳ"), gbc);
        gbc.gridy = row++;
        formContent.add(cboSemester, gbc);
        
        // Ngày đăng ký
        gbc.gridy = row++;
        formContent.add(createLabel("Ngày đăng ký"), gbc);
        gbc.gridy = row++;
        lblEnrollDate.setFont(AppTheme.FONT_BODY);
        lblEnrollDate.setForeground(AppTheme.TEXT_PRIMARY);
        formContent.add(lblEnrollDate, gbc);
        
        // Ghi chú
        gbc.gridy = row++;
        formContent.add(createLabel("Ghi chú"), gbc);
        gbc.gridy = row++;
        formContent.add(txtNote, gbc);
        
        // Spacer
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        formContent.add(Box.createVerticalGlue(), gbc);
        
        // Buttons
        gbc.gridy = row++;
        gbc.weighty = 0;
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnRegister);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        formContent.add(buttonPanel, gbc);
        
        formCard.add(formContent, BorderLayout.CENTER);
        
        // Right panel - Table Card
        CardPanel tableCard = new CardPanel(new BorderLayout(0, 12));
        
        // Search panel (2 dòng để tránh tràn/che nút)
        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        
        JPanel searchFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        searchFields.setOpaque(false);
        
        cboSearchStudent.setPreferredSize(new Dimension(150, 36));
        cboSearchCourse.setPreferredSize(new Dimension(150, 36));
        cboSearchSemester.setPreferredSize(new Dimension(120, 36));
        
        searchFields.add(createLabel("Sinh viên:"));
        searchFields.add(cboSearchStudent);
        searchFields.add(createLabel("Môn:"));
        searchFields.add(cboSearchCourse);
        searchFields.add(createLabel("Học kỳ:"));
        searchFields.add(cboSearchSemester);
        
        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        searchActions.setOpaque(false);
        searchActions.add(btnSearch);
        searchActions.add(btnExport);
        
        searchPanel.add(searchFields);
        searchPanel.add(searchActions);
        
        tableCard.add(searchPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scrollPane.getViewport().setBackground(AppTheme.SURFACE);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        
        // Add to main panel
        add(formCard, BorderLayout.WEST);
        add(tableCard, BorderLayout.CENTER);
    }
    
    /**
     * Tạo label với style
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_SMALL);
        label.setForeground(AppTheme.TEXT_SECONDARY);
        return label;
    }
    
    /**
     * Thiết lập sự kiện
     */
    private void setupEvents() {
        btnRegister.addActionListener(e -> registerCourse());
        btnDelete.addActionListener(e -> cancelEnrollment());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchEnrollments());
        btnExport.addActionListener(e -> exportToExcel());
        
        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadEnrollmentToForm(selectedRow);
                }
            }
        });
    }
    
    /**
     * Load dữ liệu vào combobox
     */
    private void loadComboBoxData() {
        try {
            // Load students
            List<Student> students = studentDAO.findAll();
            cboStudent.removeAllItems();
            for (Student student : students) {
                if (student.isStatus()) {
                    cboStudent.addItem(student);
                }
            }
            
            cboSearchStudent.removeAllItems();
            cboSearchStudent.addItem(null);
            for (Student student : students) {
                cboSearchStudent.addItem(student);
            }
            
            // Load courses
            List<Course> courses = courseDAO.findAllActive();
            cboCourse.removeAllItems();
            for (Course course : courses) {
                cboCourse.addItem(course);
            }
            
            cboSearchCourse.removeAllItems();
            cboSearchCourse.addItem(null);
            for (Course course : courses) {
                cboSearchCourse.addItem(course);
            }
            
            // Load semesters for search
            List<String> semesters = enrollmentService.getAllSemesters();
            cboSearchSemester.removeAllItems();
            cboSearchSemester.addItem("");
            for (String semester : semesters) {
                cboSearchSemester.addItem(semester);
            }
            
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
            loadDataToTable(enrollments);
            clearForm();
            loadComboBoxData();
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Load dữ liệu vào table
     */
    private void loadDataToTable(List<Enrollment> enrollments) {
        tableModel.setRowCount(0);
        for (Enrollment enrollment : enrollments) {
            Object[] row = {
                enrollment.getId(),
                enrollment.getStudentCode(),
                enrollment.getStudentName(),
                enrollment.getCourseCode(),
                enrollment.getCourseName(),
                enrollment.getSemester(),
                enrollment.getEnrollDate() != null ? 
                    enrollment.getEnrollDate().format(DATE_FORMATTER) : "",
                enrollment.getNote()
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load thông tin đăng ký vào form
     */
    private void loadEnrollmentToForm(int tableRow) {
        int modelRow = table.convertRowIndexToModel(tableRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        try {
            selectedEnrollment = enrollmentService.getEnrollmentById(id);
            if (selectedEnrollment != null) {
                // Select student
                for (int i = 0; i < cboStudent.getItemCount(); i++) {
                    Student student = cboStudent.getItemAt(i);
                    if (student != null && student.getId() == selectedEnrollment.getStudentId()) {
                        cboStudent.setSelectedIndex(i);
                        break;
                    }
                }
                
                // Select course
                for (int i = 0; i < cboCourse.getItemCount(); i++) {
                    Course course = cboCourse.getItemAt(i);
                    if (course != null && course.getId() == selectedEnrollment.getCourseId()) {
                        cboCourse.setSelectedIndex(i);
                        break;
                    }
                }
                
                // Select semester
                for (int i = 0; i < cboSemester.getItemCount(); i++) {
                    String semester = (String) cboSemester.getItemAt(i);
                    if (semester != null && semester.equals(selectedEnrollment.getSemester())) {
                        cboSemester.setSelectedIndex(i);
                        break;
                    }
                }
                
                txtNote.setText(selectedEnrollment.getNote());
                lblEnrollDate.setText(selectedEnrollment.getEnrollDate() != null ?
                    selectedEnrollment.getEnrollDate().format(DATE_FORMATTER) : "");
            }
        } catch (SQLException e) {
            showError("Lỗi tải thông tin đăng ký: " + e.getMessage());
        }
    }
    
    /**
     * Đăng ký môn học
     */
    private void registerCourse() {
        try {
            Enrollment enrollment = getEnrollmentFromForm();
            
            int id = enrollmentService.registerCourse(enrollment);
            if (id > 0) {
                showInfo("Đăng ký môn học thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            if (e.getMessage().contains("đã đăng ký")) {
                showWarning(e.getMessage());
            } else {
                showError("Lỗi đăng ký: " + e.getMessage());
            }
        }
    }
    
    /**
     * Hủy đăng ký
     */
    private void cancelEnrollment() {
        if (selectedEnrollment == null) {
            showWarning("Vui lòng chọn đăng ký cần hủy!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn hủy đăng ký môn: " + selectedEnrollment.getCourseName() + 
            "\ncho sinh viên: " + selectedEnrollment.getStudentName() + "?",
            "Xác nhận hủy đăng ký",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (enrollmentService.cancelEnrollment(selectedEnrollment.getId())) {
                    showInfo("Hủy đăng ký thành công!");
                    refreshData();
                }
            } catch (SQLException e) {
                showError("Lỗi hủy đăng ký: " + e.getMessage());
            }
        }
    }
    
    /**
     * Tìm kiếm đăng ký
     */
    private void searchEnrollments() {
        try {
            Student selectedStudent = (Student) cboSearchStudent.getSelectedItem();
            Course selectedCourse = (Course) cboSearchCourse.getSelectedItem();
            String semester = (String) cboSearchSemester.getSelectedItem();
            
            int studentId = selectedStudent != null ? selectedStudent.getId() : 0;
            int courseId = selectedCourse != null ? selectedCourse.getId() : 0;
            
            List<Enrollment> enrollments = enrollmentService.searchEnrollments(
                studentId, courseId, semester);
            loadDataToTable(enrollments);
        } catch (SQLException e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
        }
    }
    
    /**
     * Xuất danh sách ra Excel
     */
    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi lưu file Excel");
        fileChooser.setSelectedFile(new File("DanhSachDangKy.xlsx"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }
                
                List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
                ExcelExporter.exportEnrollments(enrollments, filePath);
                
                showInfo("Xuất file Excel thành công!\nFile: " + filePath);
            } catch (Exception e) {
                showError("Lỗi xuất Excel: " + e.getMessage());
            }
        }
    }
    
    /**
     * Lấy thông tin đăng ký từ form
     */
    private Enrollment getEnrollmentFromForm() {
        Enrollment enrollment = new Enrollment();
        
        Student selectedStudent = (Student) cboStudent.getSelectedItem();
        if (selectedStudent != null) {
            enrollment.setStudentId(selectedStudent.getId());
        }
        
        Course selectedCourse = (Course) cboCourse.getSelectedItem();
        if (selectedCourse != null) {
            enrollment.setCourseId(selectedCourse.getId());
        }
        
        enrollment.setSemester((String) cboSemester.getSelectedItem());
        enrollment.setEnrollDate(LocalDate.now());
        enrollment.setNote(txtNote.getText().trim());
        
        return enrollment;
    }
    
    /**
     * Xóa form
     */
    private void clearForm() {
        selectedEnrollment = null;
        if (cboStudent.getItemCount() > 0) {
            cboStudent.setSelectedIndex(0);
        }
        if (cboCourse.getItemCount() > 0) {
            cboCourse.setSelectedIndex(0);
        }
        if (cboSemester.getItemCount() > 0) {
            cboSemester.setSelectedIndex(0);
        }
        txtNote.setText("");
        lblEnrollDate.setText(LocalDate.now().format(DATE_FORMATTER));
        table.clearSelection();
    }
    
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
