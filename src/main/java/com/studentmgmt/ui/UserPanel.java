package com.studentmgmt.ui;

import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.dao.UserDAO;
import com.studentmgmt.model.Student;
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
 * Panel quản lý tài khoản người dùng (chỉ dành cho Admin)
 */
public class UserPanel extends JPanel {
    
    private final User currentUser;
    private final UserDAO userDAO;
    private final StudentDAO studentDAO;
    
    // Form components
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cboRole;
    private JComboBox<Student> cboStudent;
    private JComboBox<String> cboStatus;
    
    // Table
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Buttons
    private RoundedButton btnAdd;
    private RoundedButton btnUpdate;
    private RoundedButton btnDelete;
    private RoundedButton btnResetPassword;
    private RoundedButton btnClear;
    
    // Current selected user
    private User selectedUser;
    
    public UserPanel(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        this.studentDAO = new StudentDAO();
        
        initComponents();
        setupLayout();
        setupEvents();
        loadStudents();
        refreshData();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        // Form fields
        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);
        cboRole = new JComboBox<>(new String[]{"USER", "ADMIN"});
        cboStudent = new JComboBox<>();
        cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Khóa"});
        
        // Buttons
        btnAdd = RoundedButton.success("Thêm");
        btnUpdate = RoundedButton.primary("Sửa");
        btnDelete = RoundedButton.danger("Xóa");
        btnResetPassword = RoundedButton.warning("Đặt lại MK");
        btnClear = RoundedButton.secondary("Làm mới");
        
        // Table
        String[] columns = {"ID", "Tên đăng nhập", "Vai trò", "Sinh viên liên kết", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(new TableRowSorter<>(tableModel));
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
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
        
        JLabel lblFormTitle = new JLabel("Thông tin tài khoản");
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
        
        // Username
        gbc.gridx = 0; gbc.gridy = row++;
        formContent.add(createLabel("Tên đăng nhập"), gbc);
        gbc.gridy = row++;
        formContent.add(txtUsername, gbc);
        
        // Password
        gbc.gridy = row++;
        formContent.add(createLabel("Mật khẩu (để trống nếu không đổi)"), gbc);
        gbc.gridy = row++;
        formContent.add(txtPassword, gbc);
        
        // Role
        gbc.gridy = row++;
        formContent.add(createLabel("Vai trò"), gbc);
        gbc.gridy = row++;
        formContent.add(cboRole, gbc);
        
        // Student link
        gbc.gridy = row++;
        formContent.add(createLabel("Liên kết sinh viên (tùy chọn)"), gbc);
        gbc.gridy = row++;
        formContent.add(cboStudent, gbc);
        
        // Status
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
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnResetPassword);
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
        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnResetPassword.addActionListener(e -> resetPassword());
        btnClear.addActionListener(e -> clearForm());
        
        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadUserToForm(selectedRow);
                }
            }
        });
    }
    
    /**
     * Load danh sách sinh viên
     */
    private void loadStudents() {
        try {
            List<Student> students = studentDAO.findStudentsWithoutAccount();
            cboStudent.removeAllItems();
            cboStudent.addItem(null); // Option for no student link
            for (Student student : students) {
                cboStudent.addItem(student);
            }
        } catch (SQLException e) {
            showError("Lỗi tải danh sách sinh viên: " + e.getMessage());
        }
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            List<User> users = userDAO.findAll();
            loadDataToTable(users);
            clearForm();
            loadStudents();
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Load dữ liệu vào table
     */
    private void loadDataToTable(List<User> users) {
        tableModel.setRowCount(0);
        for (User user : users) {
            Object[] row = {
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStudentName() != null ? user.getStudentName() : "-",
                user.isStatus() ? "Hoạt động" : "Khóa"
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load thông tin user vào form
     */
    private void loadUserToForm(int tableRow) {
        int modelRow = table.convertRowIndexToModel(tableRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        try {
            selectedUser = userDAO.findById(id);
            if (selectedUser != null) {
                txtUsername.setText(selectedUser.getUsername());
                txtPassword.setText("");
                cboRole.setSelectedItem(selectedUser.getRole());
                cboStatus.setSelectedIndex(selectedUser.isStatus() ? 0 : 1);
                
                // Select student if linked
                if (selectedUser.getStudentId() != null) {
                    for (int i = 0; i < cboStudent.getItemCount(); i++) {
                        Student s = cboStudent.getItemAt(i);
                        if (s != null && s.getId() == selectedUser.getStudentId()) {
                            cboStudent.setSelectedIndex(i);
                            break;
                        }
                    }
                } else {
                    cboStudent.setSelectedIndex(0);
                }
            }
        } catch (SQLException e) {
            showError("Lỗi tải thông tin user: " + e.getMessage());
        }
    }
    
    /**
     * Thêm user mới
     */
    private void addUser() {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            
            if (username.isEmpty()) {
                showWarning("Vui lòng nhập tên đăng nhập!");
                return;
            }
            
            if (username.length() < 4) {
                showWarning("Tên đăng nhập phải có ít nhất 4 ký tự!");
                return;
            }
            
            if (password.isEmpty()) {
                showWarning("Vui lòng nhập mật khẩu!");
                return;
            }
            
            if (password.length() < 6) {
                showWarning("Mật khẩu phải có ít nhất 6 ký tự!");
                return;
            }
            
            // Check username exists
            if (userDAO.findByUsername(username) != null) {
                showWarning("Tên đăng nhập đã tồn tại!");
                return;
            }
            
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole((String) cboRole.getSelectedItem());
            user.setStatus(cboStatus.getSelectedIndex() == 0);
            
            Student selectedStudent = (Student) cboStudent.getSelectedItem();
            if (selectedStudent != null) {
                user.setStudentId(selectedStudent.getId());
            }
            
            int id = userDAO.insert(user);
            if (id > 0) {
                showInfo("Thêm tài khoản thành công!");
                refreshData();
            }
        } catch (SQLException e) {
            showError("Lỗi thêm tài khoản: " + e.getMessage());
        }
    }
    
    /**
     * Cập nhật user
     */
    private void updateUser() {
        if (selectedUser == null) {
            showWarning("Vui lòng chọn tài khoản cần sửa!");
            return;
        }
        
        // Prevent editing own account role
        if (selectedUser.getId() == currentUser.getId()) {
            showWarning("Bạn không thể thay đổi vai trò của chính mình!");
            cboRole.setSelectedItem(currentUser.getRole());
        }
        
        try {
            String username = txtUsername.getText().trim();
            
            if (username.isEmpty()) {
                showWarning("Vui lòng nhập tên đăng nhập!");
                return;
            }
            
            // Check username exists (exclude current user)
            if (userDAO.isUsernameExists(username, selectedUser.getId())) {
                showWarning("Tên đăng nhập đã tồn tại!");
                return;
            }
            
            selectedUser.setUsername(username);
            if (selectedUser.getId() != currentUser.getId()) {
                selectedUser.setRole((String) cboRole.getSelectedItem());
            }
            selectedUser.setStatus(cboStatus.getSelectedIndex() == 0);
            
            if (userDAO.update(selectedUser)) {
                showInfo("Cập nhật tài khoản thành công!");
                refreshData();
            }
        } catch (SQLException e) {
            showError("Lỗi cập nhật tài khoản: " + e.getMessage());
        }
    }
    
    /**
     * Xóa user
     */
    private void deleteUser() {
        if (selectedUser == null) {
            showWarning("Vui lòng chọn tài khoản cần xóa!");
            return;
        }
        
        // Prevent deleting own account
        if (selectedUser.getId() == currentUser.getId()) {
            showWarning("Bạn không thể xóa tài khoản của chính mình!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa tài khoản: " + selectedUser.getUsername() + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (userDAO.delete(selectedUser.getId())) {
                    showInfo("Xóa tài khoản thành công!");
                    refreshData();
                }
            } catch (SQLException e) {
                showError("Lỗi xóa tài khoản: " + e.getMessage());
            }
        }
    }
    
    /**
     * Đặt lại mật khẩu
     */
    private void resetPassword() {
        if (selectedUser == null) {
            showWarning("Vui lòng chọn tài khoản cần đặt lại mật khẩu!");
            return;
        }
        
        String newPassword = JOptionPane.showInputDialog(this,
            "Nhập mật khẩu mới cho " + selectedUser.getUsername() + ":",
            "Đặt lại mật khẩu",
            JOptionPane.QUESTION_MESSAGE);
        
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (newPassword.length() < 6) {
                showWarning("Mật khẩu phải có ít nhất 6 ký tự!");
                return;
            }
            
            try {
                if (userDAO.updatePassword(selectedUser.getId(), newPassword)) {
                    showInfo("Đặt lại mật khẩu thành công!");
                }
            } catch (SQLException e) {
                showError("Lỗi đặt lại mật khẩu: " + e.getMessage());
            }
        }
    }
    
    /**
     * Xóa form
     */
    private void clearForm() {
        selectedUser = null;
        txtUsername.setText("");
        txtPassword.setText("");
        cboRole.setSelectedIndex(0);
        cboStudent.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
        txtUsername.requestFocus();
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
