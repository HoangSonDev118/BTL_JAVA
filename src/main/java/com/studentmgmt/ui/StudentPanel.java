package com.studentmgmt.ui;

import com.studentmgmt.dao.ClassRoomDAO;
import com.studentmgmt.model.ClassRoom;
import com.studentmgmt.model.Student;
import com.studentmgmt.model.User;
import com.studentmgmt.service.StudentService;
import com.studentmgmt.util.ExcelExporter;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Panel quản lý sinh viên - Thiết kế hiện đại
 */
public class StudentPanel extends JPanel {
    
    private final User currentUser;
    private final StudentService studentService;
    private final ClassRoomDAO classRoomDAO;
    
    // Form components
    private JTextField txtStudentCode;
    private JTextField txtFullName;
    private JComboBox<String> cboGender;
    private JTextField txtDob;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JComboBox<ClassRoom> cboClass;
    private JComboBox<String> cboStatus;
    
    // Search components
    private JTextField txtSearch;
    private JComboBox<ClassRoom> cboSearchClass;
    private JComboBox<String> cboSearchStatus;
    
    // Table
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Buttons
    private RoundedButton btnAdd;
    private RoundedButton btnUpdate;
    private RoundedButton btnDelete;
    private RoundedButton btnClear;
    private RoundedButton btnSearch;
    private RoundedButton btnExport;
    
    // Current selected student
    private Student selectedStudent;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public StudentPanel(User user) {
        this.currentUser = user;
        this.studentService = new StudentService();
        this.classRoomDAO = new ClassRoomDAO();
        
        initComponents();
        setupLayout();
        setupEvents();
        loadClassRooms();
        refreshData();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        // Form fields
        txtStudentCode = new JTextField(15);
        txtFullName = new JTextField(20);
        cboGender = new JComboBox<>(new String[]{"Nam", "Nữ"});
        txtDob = new JTextField(10);
        txtDob.setToolTipText("Định dạng: dd/MM/yyyy");
        txtPhone = new JTextField(12);
        txtEmail = new JTextField(20);
        cboClass = new JComboBox<>();
        cboStatus = new JComboBox<>(new String[]{"Đang học", "Nghỉ học"});
        
        // Search fields
        txtSearch = new JTextField(15);
        txtSearch.setToolTipText("Tìm theo mã SV hoặc họ tên");
        cboSearchClass = new JComboBox<>();
        cboSearchStatus = new JComboBox<>(new String[]{"Tất cả", "Đang học", "Nghỉ học"});
        
        // Buttons
        btnAdd = RoundedButton.success("Thêm");
        btnUpdate = RoundedButton.primary("Sửa");
        btnDelete = RoundedButton.danger("Xóa");
        btnClear = RoundedButton.secondary("Làm mới");
        btnSearch = RoundedButton.primary("Tìm kiếm");
        btnExport = RoundedButton.success("Xuất Excel");
        
        // Table
        String[] columns = {"ID", "Mã SV", "Họ và tên", "Giới tính", "Ngày sinh", 
                           "Điện thoại", "Email", "Lớp", "Trạng thái"};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setPreferredWidth(70);
        
        // Disable write actions for non-admin users
        if (!currentUser.isAdmin()) {
            btnAdd.setEnabled(false);
            btnAdd.setToolTipText("Chỉ Admin mới có quyền thêm");
            btnUpdate.setEnabled(false);
            btnUpdate.setToolTipText("Chỉ Admin mới có quyền sửa");
            btnDelete.setEnabled(false);
            btnDelete.setToolTipText("Chỉ Admin mới có quyền xóa");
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
        
        // Form header
        JLabel lblFormTitle = new JLabel("Thông tin sinh viên");
        lblFormTitle.setFont(AppTheme.FONT_HEADING);
        lblFormTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblFormTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        formCard.add(lblFormTitle, BorderLayout.NORTH);
        
        // Form content
        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        int row = 0;
        
        // Mã SV
        gbc.gridx = 0; gbc.gridy = row++;
        formContent.add(createLabel("Mã sinh viên"), gbc);
        gbc.gridy = row++;
        formContent.add(txtStudentCode, gbc);
        
        // Họ tên
        gbc.gridy = row++;
        formContent.add(createLabel("Họ và tên"), gbc);
        gbc.gridy = row++;
        formContent.add(txtFullName, gbc);
        
        // Giới tính + Ngày sinh (2 columns)
        gbc.gridy = row++;
        JPanel row1 = new JPanel(new GridLayout(1, 2, 10, 0));
        row1.setOpaque(false);
        JPanel genderPanel = new JPanel(new BorderLayout(0, 6));
        genderPanel.setOpaque(false);
        genderPanel.add(createLabel("Giới tính"), BorderLayout.NORTH);
        genderPanel.add(cboGender, BorderLayout.CENTER);
        JPanel dobPanel = new JPanel(new BorderLayout(0, 6));
        dobPanel.setOpaque(false);
        dobPanel.add(createLabel("Ngày sinh"), BorderLayout.NORTH);
        dobPanel.add(txtDob, BorderLayout.CENTER);
        row1.add(genderPanel);
        row1.add(dobPanel);
        formContent.add(row1, gbc);
        
        // Điện thoại
        gbc.gridy = row++;
        formContent.add(createLabel("Điện thoại"), gbc);
        gbc.gridy = row++;
        formContent.add(txtPhone, gbc);
        
        // Email
        gbc.gridy = row++;
        formContent.add(createLabel("Email"), gbc);
        gbc.gridy = row++;
        formContent.add(txtEmail, gbc);
        
        // Lớp
        gbc.gridy = row++;
        formContent.add(createLabel("Lớp"), gbc);
        gbc.gridy = row++;
        formContent.add(cboClass, gbc);
        
        // Trạng thái
        gbc.gridy = row++;
        formContent.add(createLabel("Trạng thái"), gbc);
        gbc.gridy = row++;
        formContent.add(cboStatus, gbc);
        
        // Spacer
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        formContent.add(Box.createVerticalGlue(), gbc);
        
        // Buttons
        gbc.gridy = row++;
        gbc.weighty = 0;
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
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
        
        txtSearch.setPreferredSize(new Dimension(180, 36));
        cboSearchClass.setPreferredSize(new Dimension(140, 36));
        cboSearchStatus.setPreferredSize(new Dimension(110, 36));
        
        searchFields.add(createLabel("Tìm kiếm:"));
        searchFields.add(txtSearch);
        searchFields.add(createLabel("Lớp:"));
        searchFields.add(cboSearchClass);
        searchFields.add(createLabel("Trạng thái:"));
        searchFields.add(cboSearchStatus);
        
        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        searchActions.setOpaque(false);
        searchActions.add(btnSearch);
        searchActions.add(btnExport);
        
        searchPanel.add(searchFields);
        searchPanel.add(searchActions);
        
        tableCard.add(searchPanel, BorderLayout.NORTH);
        
        // Table with styled scroll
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
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchStudents());
        btnExport.addActionListener(e -> exportToExcel());
        
        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadStudentToForm(selectedRow);
                }
            }
        });
        
        // Enter key for search
        txtSearch.addActionListener(e -> searchStudents());
    }
    
    /**
     * Load danh sách lớp vào combobox
     */
    private void loadClassRooms() {
        try {
            List<ClassRoom> classRooms = classRoomDAO.findAllActive();
            
            cboClass.removeAllItems();
            for (ClassRoom classRoom : classRooms) {
                cboClass.addItem(classRoom);
            }
            
            cboSearchClass.removeAllItems();
            cboSearchClass.addItem(new ClassRoom(0, "", "Tất cả", "", true));
            for (ClassRoom classRoom : classRooms) {
                cboSearchClass.addItem(classRoom);
            }
        } catch (SQLException e) {
            showError("Lỗi tải danh sách lớp: " + e.getMessage());
        }
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            List<Student> students = studentService.getAllStudents();
            loadDataToTable(students);
            clearForm();
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Load dữ liệu vào table
     */
    private void loadDataToTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            Object[] row = {
                student.getId(),
                student.getStudentCode(),
                student.getFullName(),
                student.getGender(),
                student.getDob() != null ? student.getDob().format(DATE_FORMATTER) : "",
                student.getPhone(),
                student.getEmail(),
                student.getClassName(),
                student.isStatus() ? "Đang học" : "Nghỉ học"
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load thông tin sinh viên vào form
     */
    private void loadStudentToForm(int tableRow) {
        int modelRow = table.convertRowIndexToModel(tableRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        try {
            selectedStudent = studentService.getStudentById(id);
            if (selectedStudent != null) {
                txtStudentCode.setText(selectedStudent.getStudentCode());
                txtFullName.setText(selectedStudent.getFullName());
                cboGender.setSelectedItem(selectedStudent.getGender());
                txtDob.setText(selectedStudent.getDob() != null ? 
                              selectedStudent.getDob().format(DATE_FORMATTER) : "");
                txtPhone.setText(selectedStudent.getPhone());
                txtEmail.setText(selectedStudent.getEmail());
                cboStatus.setSelectedIndex(selectedStudent.isStatus() ? 0 : 1);
                
                // Select class
                for (int i = 0; i < cboClass.getItemCount(); i++) {
                    ClassRoom classRoom = cboClass.getItemAt(i);
                    if (classRoom.getId() == selectedStudent.getClassId()) {
                        cboClass.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            showError("Lỗi tải thông tin sinh viên: " + e.getMessage());
        }
    }
    
    /**
     * Thêm sinh viên
     */
    private void addStudent() {
        if (!currentUser.isAdmin()) {
            showWarning("Chỉ Admin mới có quyền thêm sinh viên!");
            return;
        }
        try {
            Student student = getStudentFromForm();
            student.setId(0);
            
            int id = studentService.addStudent(student);
            if (id > 0) {
                showInfo("Thêm sinh viên thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi thêm sinh viên: " + e.getMessage());
        }
    }
    
    /**
     * Cập nhật sinh viên
     */
    private void updateStudent() {
        if (!currentUser.isAdmin()) {
            showWarning("Chỉ Admin mới có quyền sửa sinh viên!");
            return;
        }
        if (selectedStudent == null) {
            showWarning("Vui lòng chọn sinh viên cần sửa!");
            return;
        }
        
        try {
            Student student = getStudentFromForm();
            student.setId(selectedStudent.getId());
            
            if (studentService.updateStudent(student)) {
                showInfo("Cập nhật sinh viên thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cập nhật sinh viên: " + e.getMessage());
        }
    }
    
    /**
     * Xóa sinh viên
     */
    private void deleteStudent() {
        if (!currentUser.isAdmin()) {
            showWarning("Chỉ Admin mới có quyền xóa sinh viên!");
            return;
        }
        if (selectedStudent == null) {
            showWarning("Vui lòng chọn sinh viên cần xóa!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa sinh viên: " + selectedStudent.getFullName() + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (studentService.deleteStudent(selectedStudent.getId())) {
                    showInfo("Xóa sinh viên thành công!");
                    refreshData();
                }
            } catch (SQLException e) {
                showError("Lỗi xóa sinh viên: " + e.getMessage());
            }
        }
    }
    
    /**
     * Tìm kiếm sinh viên
     */
    private void searchStudents() {
        try {
            String keyword = txtSearch.getText().trim();
            ClassRoom selectedClass = (ClassRoom) cboSearchClass.getSelectedItem();
            int classId = selectedClass != null ? selectedClass.getId() : 0;
            int status = cboSearchStatus.getSelectedIndex() - 1; // -1 = tất cả, 0 = nghỉ, 1 = đang học
            
            List<Student> students = studentService.searchStudents(keyword, classId, status);
            loadDataToTable(students);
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
        fileChooser.setSelectedFile(new File("DanhSachSinhVien.xlsx"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }
                
                List<Student> students = studentService.getAllStudents();
                ExcelExporter.exportStudents(students, filePath);
                
                showInfo("Xuất file Excel thành công!\nFile: " + filePath);
            } catch (Exception e) {
                showError("Lỗi xuất Excel: " + e.getMessage());
            }
        }
    }
    
    /**
     * Lấy thông tin sinh viên từ form
     */
    private Student getStudentFromForm() {
        Student student = new Student();
        student.setStudentCode(txtStudentCode.getText().trim());
        student.setFullName(txtFullName.getText().trim());
        student.setGender((String) cboGender.getSelectedItem());
        
        // Parse date
        String dobStr = txtDob.getText().trim();
        if (!dobStr.isEmpty()) {
            try {
                student.setDob(LocalDate.parse(dobStr, DATE_FORMATTER));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Ngày sinh không đúng định dạng (dd/MM/yyyy)!");
            }
        }
        
        student.setPhone(txtPhone.getText().trim());
        student.setEmail(txtEmail.getText().trim());
        student.setStatus(cboStatus.getSelectedIndex() == 0);
        
        ClassRoom selectedClass = (ClassRoom) cboClass.getSelectedItem();
        if (selectedClass != null) {
            student.setClassId(selectedClass.getId());
        }
        
        return student;
    }
    
    /**
     * Xóa form
     */
    private void clearForm() {
        selectedStudent = null;
        txtStudentCode.setText("");
        txtFullName.setText("");
        cboGender.setSelectedIndex(0);
        txtDob.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        if (cboClass.getItemCount() > 0) {
            cboClass.setSelectedIndex(0);
        }
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
        txtStudentCode.requestFocus();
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
