package com.studentmgmt.ui;

import com.studentmgmt.dao.ClassRoomDAO;
import com.studentmgmt.model.ClassRoom;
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
 * Panel quản lý lớp học - Thiết kế hiện đại
 */
public class ClassPanel extends JPanel {
    
    private final User currentUser;
    private final ClassRoomDAO classRoomDAO;
    
    // Form components
    private JTextField txtCode;
    private JTextField txtName;
    private JTextField txtDepartment;
    private JComboBox<String> cboStatus;
    
    // Table
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Buttons
    private RoundedButton btnAdd;
    private RoundedButton btnUpdate;
    private RoundedButton btnDelete;
    private RoundedButton btnClear;
    
    // Current selected class
    private ClassRoom selectedClass;
    
    public ClassPanel(User user) {
        this.currentUser = user;
        this.classRoomDAO = new ClassRoomDAO();
        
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
        txtCode = new JTextField(15);
        txtName = new JTextField(20);
        txtDepartment = new JTextField(20);
        cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Ngừng hoạt động"});
        
        // Buttons
        btnAdd = RoundedButton.success("Thêm");
        btnUpdate = RoundedButton.primary("Sửa");
        btnDelete = RoundedButton.danger("Xóa");
        btnClear = RoundedButton.secondary("Làm mới");
        
        // Table
        String[] columns = {"ID", "Mã lớp", "Tên lớp", "Khoa/Bộ môn", "Số SV", "Trạng thái"};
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
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        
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
        
        JLabel lblFormTitle = new JLabel("Thông tin lớp học");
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
        
        // Mã lớp
        gbc.gridx = 0; gbc.gridy = row++;
        formContent.add(createLabel("Mã lớp"), gbc);
        gbc.gridy = row++;
        formContent.add(txtCode, gbc);
        
        // Tên lớp
        gbc.gridy = row++;
        formContent.add(createLabel("Tên lớp"), gbc);
        gbc.gridy = row++;
        formContent.add(txtName, gbc);
        
        // Khoa
        gbc.gridy = row++;
        formContent.add(createLabel("Khoa/Bộ môn"), gbc);
        gbc.gridy = row++;
        formContent.add(txtDepartment, gbc);
        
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
        btnAdd.addActionListener(e -> addClass());
        btnUpdate.addActionListener(e -> updateClass());
        btnDelete.addActionListener(e -> deleteClass());
        btnClear.addActionListener(e -> clearForm());
        
        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadClassToForm(selectedRow);
                }
            }
        });
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            List<ClassRoom> classRooms = classRoomDAO.findAll();
            loadDataToTable(classRooms);
            clearForm();
        } catch (SQLException e) {
            showError("Lỗi tải dữ liệu: " + e.getMessage());
        }
    }
    
    /**
     * Load dữ liệu vào table
     */
    private void loadDataToTable(List<ClassRoom> classRooms) throws SQLException {
        tableModel.setRowCount(0);
        for (ClassRoom classRoom : classRooms) {
            int studentCount = classRoomDAO.countStudentsInClass(classRoom.getId());
            Object[] row = {
                classRoom.getId(),
                classRoom.getCode(),
                classRoom.getName(),
                classRoom.getDepartment(),
                studentCount,
                classRoom.isStatus() ? "Hoạt động" : "Ngừng hoạt động"
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load thông tin lớp vào form
     */
    private void loadClassToForm(int tableRow) {
        int modelRow = table.convertRowIndexToModel(tableRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        
        try {
            selectedClass = classRoomDAO.findById(id);
            if (selectedClass != null) {
                txtCode.setText(selectedClass.getCode());
                txtName.setText(selectedClass.getName());
                txtDepartment.setText(selectedClass.getDepartment());
                cboStatus.setSelectedIndex(selectedClass.isStatus() ? 0 : 1);
            }
        } catch (SQLException e) {
            showError("Lỗi tải thông tin lớp: " + e.getMessage());
        }
    }
    
    /**
     * Thêm lớp
     */
    private void addClass() {
        try {
            ClassRoom classRoom = getClassFromForm();
            validateClass(classRoom, true);
            
            int id = classRoomDAO.insert(classRoom);
            if (id > 0) {
                showInfo("Thêm lớp thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi thêm lớp: " + e.getMessage());
        }
    }
    
    /**
     * Cập nhật lớp
     */
    private void updateClass() {
        if (selectedClass == null) {
            showWarning("Vui lòng chọn lớp cần sửa!");
            return;
        }
        
        try {
            ClassRoom classRoom = getClassFromForm();
            classRoom.setId(selectedClass.getId());
            validateClass(classRoom, false);
            
            if (classRoomDAO.update(classRoom)) {
                showInfo("Cập nhật lớp thành công!");
                refreshData();
            }
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cập nhật lớp: " + e.getMessage());
        }
    }
    
    /**
     * Xóa lớp
     */
    private void deleteClass() {
        if (selectedClass == null) {
            showWarning("Vui lòng chọn lớp cần xóa!");
            return;
        }
        
        try {
            int studentCount = classRoomDAO.countStudentsInClass(selectedClass.getId());
            if (studentCount > 0) {
                showWarning("Không thể xóa lớp có sinh viên!\nSố sinh viên: " + studentCount);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa lớp: " + selectedClass.getName() + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (classRoomDAO.delete(selectedClass.getId())) {
                    showInfo("Xóa lớp thành công!");
                    refreshData();
                }
            }
        } catch (SQLException e) {
            showError("Lỗi xóa lớp: " + e.getMessage());
        }
    }
    
    /**
     * Validate dữ liệu lớp
     */
    private void validateClass(ClassRoom classRoom, boolean isNew) throws SQLException {
        if (classRoom.getCode() == null || classRoom.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã lớp không được để trống!");
        }
        if (classRoom.getName() == null || classRoom.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên lớp không được để trống!");
        }
        
        int excludeId = isNew ? 0 : classRoom.getId();
        if (classRoomDAO.isCodeExists(classRoom.getCode(), excludeId)) {
            throw new IllegalArgumentException("Mã lớp đã tồn tại!");
        }
    }
    
    /**
     * Lấy thông tin lớp từ form
     */
    private ClassRoom getClassFromForm() {
        ClassRoom classRoom = new ClassRoom();
        classRoom.setCode(txtCode.getText().trim());
        classRoom.setName(txtName.getText().trim());
        classRoom.setDepartment(txtDepartment.getText().trim());
        classRoom.setStatus(cboStatus.getSelectedIndex() == 0);
        return classRoom;
    }
    
    /**
     * Xóa form
     */
    private void clearForm() {
        selectedClass = null;
        txtCode.setText("");
        txtName.setText("");
        txtDepartment.setText("");
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
        txtCode.requestFocus();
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
