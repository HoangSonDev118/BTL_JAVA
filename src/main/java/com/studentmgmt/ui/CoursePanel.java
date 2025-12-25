package com.studentmgmt.ui;

import com.studentmgmt.dao.CourseDAO;
import com.studentmgmt.model.Course;
import com.studentmgmt.model.User;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel quản lý môn học - Thiết kế hiện đại
 */
public class CoursePanel extends JPanel {
    
    private final User currentUser;
    private final CourseDAO courseDAO;
    
    // Form components
    private JTextField txtCourseCode;
    private JTextField txtCourseName;
    private JSpinner spnCredits;
    private JComboBox<String> cboStatus;
    
    // Table
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Buttons
    private RoundedButton btnAdd;
    private RoundedButton btnUpdate;
    private RoundedButton btnDelete;
    private RoundedButton btnClear;
    
    // Current selected course
    private Course selectedCourse;
    
    public CoursePanel(User user) {
        this.currentUser = user;
        this.courseDAO = new CourseDAO();
        
        initComponents();
        setupLayout();
        setupEvents();
        refreshData();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        // Form fields
        txtCourseCode = new JTextField(15);
        txtCourseName = new JTextField(25);
        spnCredits = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Ngừng hoạt động"});
        
        // Buttons
        btnAdd = RoundedButton.success("Thêm");
        btnUpdate = RoundedButton.primary("Sửa");
        btnDelete = RoundedButton.danger("Xóa");
        btnClear = RoundedButton.secondary("Làm mới");
        
        // Table
        String[] columns = {"ID", "Mã môn", "Tên môn học", "Số tín chỉ", "Trạng thái"};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        
        // Disable buttons for non-admin users
        if (!currentUser.isAdmin()) {
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            btnAdd.setToolTipText("Chỉ Admin mới có quyền thêm");
            btnUpdate.setToolTipText("Chỉ Admin mới có quyền sửa");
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
        
        JLabel lblFormTitle = new JLabel("Thông tin môn học");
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
        
        // Mã môn
        gbc.gridx = 0; gbc.gridy = row++;
        formContent.add(createLabel("Mã môn học"), gbc);
        gbc.gridy = row++;
        formContent.add(txtCourseCode, gbc);
        
        // Tên môn
        gbc.gridy = row++;
        formContent.add(createLabel("Tên môn học"), gbc);
        gbc.gridy = row++;
        formContent.add(txtCourseName, gbc);
        
        // Số tín chỉ
        gbc.gridy = row++;
        formContent.add(createLabel("Số tín chỉ"), gbc);
        gbc.gridy = row++;
        formContent.add(spnCredits, gbc);
        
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
        btnAdd.addActionListener(e -> addCourse());
        btnUpdate.addActionListener(e -> updateCourse());
        btnDelete.addActionListener(e -> deleteCourse());
        btnClear.addActionListener(e -> clearForm());
        
        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadCourseToForm(selectedRow);
                }
            }
        });
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            List<Course> courses = courseDAO.findAll();
            loadDataToTable(courses);
            clearForm();
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Load dữ liệu vào table
     */
    private void loadDataToTable(List<Course> courses) {
        tableModel.setRowCount(0);
        for (Course course : courses) {
            Object[] row = {
                course.getId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getCredits(),
                course.isStatus() ? "Hoạt động" : "Ngừng hoạt động"
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load thông tin môn học vào form
     */
    private void loadCourseToForm(int tableRow) {
        int modelRow = table.convertRowIndexToModel(tableRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        try {
            selectedCourse = courseDAO.findById(id);
            if (selectedCourse != null) {
                txtCourseCode.setText(selectedCourse.getCourseCode());
                txtCourseName.setText(selectedCourse.getCourseName());
                spnCredits.setValue(selectedCourse.getCredits());
                cboStatus.setSelectedIndex(selectedCourse.isStatus() ? 0 : 1);
            }
        } catch (SQLException e) {
            showError("Lỗi tải thông tin môn học: " + e.getMessage());
        }
    }
    
    /**
     * Thêm môn học
     */
    private void addCourse() {
        try {
            Course course = getCourseFromForm();
            validateCourse(course, true);
            
            int id = courseDAO.insert(course);
            if (id > 0) {
                showInfo("Thêm môn học thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi thêm môn học: " + e.getMessage());
        }
    }
    
    /**
     * Cập nhật môn học
     */
    private void updateCourse() {
        if (selectedCourse == null) {
            showWarning("Vui lòng chọn môn học cần sửa!");
            return;
        }
        
        try {
            Course course = getCourseFromForm();
            course.setId(selectedCourse.getId());
            validateCourse(course, false);
            
            if (courseDAO.update(course)) {
                showInfo("Cập nhật môn học thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cập nhật môn học: " + e.getMessage());
        }
    }
    
    /**
     * Xóa môn học
     */
    private void deleteCourse() {
        if (selectedCourse == null) {
            showWarning("Vui lòng chọn môn học cần xóa!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa môn học: " + selectedCourse.getCourseName() + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (courseDAO.delete(selectedCourse.getId())) {
                    showInfo("Xóa môn học thành công!");
                    refreshData();
                }
            } catch (SQLException e) {
                if (e.getMessage().contains("foreign key")) {
                    showError("Không thể xóa môn học đã có sinh viên đăng ký!");
                } else {
                    showError("Lỗi xóa môn học: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Validate dữ liệu môn học
     */
    private void validateCourse(Course course, boolean isNew) throws SQLException {
        if (course.getCourseCode() == null || course.getCourseCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã môn học không được để trống!");
        }
        if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên môn học không được để trống!");
        }
        if (course.getCredits() < 1 || course.getCredits() > 10) {
            throw new IllegalArgumentException("Số tín chỉ phải từ 1 đến 10!");
        }
        
        int excludeId = isNew ? 0 : course.getId();
        if (courseDAO.isCourseCodeExists(course.getCourseCode(), excludeId)) {
            throw new IllegalArgumentException("Mã môn học đã tồn tại!");
        }
    }
    
    /**
     * Lấy thông tin môn học từ form
     */
    private Course getCourseFromForm() {
        Course course = new Course();
        course.setCourseCode(txtCourseCode.getText().trim());
        course.setCourseName(txtCourseName.getText().trim());
        course.setCredits((Integer) spnCredits.getValue());
        course.setStatus(cboStatus.getSelectedIndex() == 0);
        return course;
    }
    
    /**
     * Xóa form
     */
    private void clearForm() {
        selectedCourse = null;
        txtCourseCode.setText("");
        txtCourseName.setText("");
        spnCredits.setValue(3);
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
        txtCourseCode.requestFocus();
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
