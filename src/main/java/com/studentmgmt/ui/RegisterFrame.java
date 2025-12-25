package com.studentmgmt.ui;

import com.studentmgmt.dao.StudentDAO;
import com.studentmgmt.dao.UserDAO;
import com.studentmgmt.model.Student;
import com.studentmgmt.model.User;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.RoundedButton;
import com.studentmgmt.ui.components.RoundedTextField;
import com.studentmgmt.ui.components.RoundedPasswordField;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.util.List;

/**
 * Frame đăng ký tài khoản cho sinh viên
 */
public class RegisterFrame extends JFrame {
    
    private RoundedTextField txtUsername;
    private RoundedPasswordField txtPassword;
    private RoundedPasswordField txtConfirmPassword;
    private JComboBox<Student> cboStudent;
    private JLabel lblStatus;
    private RoundedButton btnRegister;
    private RoundedButton btnBack;
    
    private final UserDAO userDAO;
    private final StudentDAO studentDAO;
    
    public RegisterFrame() {
        AppTheme.apply();
        userDAO = new UserDAO();
        studentDAO = new StudentDAO();
        initComponents();
        setupLayout();
        setupEvents();
        loadStudentsWithoutAccount();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        setTitle("Đăng ký tài khoản - Student Manager");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setUndecorated(true);
        
        txtUsername = new RoundedTextField("Nhập tên đăng nhập");
        txtPassword = new RoundedPasswordField("Nhập mật khẩu");
        txtConfirmPassword = new RoundedPasswordField("Xác nhận mật khẩu");
        cboStudent = new JComboBox<>();
        btnRegister = RoundedButton.success("Đăng ký");
        btnBack = RoundedButton.secondary("Quay lại");
        lblStatus = new JLabel(" ");
        lblStatus.setForeground(AppTheme.DANGER);
        lblStatus.setFont(AppTheme.FONT_SMALL);
    }
    
    /**
     * Thiết lập layout
     */
    private void setupLayout() {
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setPreferredSize(new Dimension(450, 550));
        
        // Left accent bar
        JPanel accentBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, AppTheme.SUCCESS,
                    0, getHeight(), new Color(16, 185, 129)
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 0));
                g2.dispose();
            }
        };
        accentBar.setOpaque(false);
        accentBar.setPreferredSize(new Dimension(8, 0));
        mainPanel.add(accentBar, BorderLayout.WEST);
        
        // Content panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        
        // Close button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        JLabel btnClose = new JLabel("✕");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        btnClose.setForeground(AppTheme.TEXT_MUTED);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                goBack();
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnClose.setForeground(AppTheme.DANGER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnClose.setForeground(AppTheme.TEXT_MUTED);
            }
        });
        topBar.add(btnClose);
        gbc.insets = new Insets(0, 0, 20, 0);
        contentPanel.add(topBar, gbc);
        
        // Icon
        JLabel lblIcon = new JLabel("📝");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(0, 0, 10, 0);
        contentPanel.add(lblIcon, gbc);
        
        // Title
        JLabel lblTitle = new JLabel("Đăng ký tài khoản");
        lblTitle.setFont(AppTheme.FONT_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(0, 0, 5, 0);
        contentPanel.add(lblTitle, gbc);
        
        JLabel lblSubtitle = new JLabel("Dành cho sinh viên");
        lblSubtitle.setFont(AppTheme.FONT_BODY);
        lblSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(0, 0, 25, 0);
        contentPanel.add(lblSubtitle, gbc);
        
        // Student selection
        JLabel lblStudent = new JLabel("Chọn sinh viên");
        lblStudent.setFont(AppTheme.FONT_SMALL);
        lblStudent.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        contentPanel.add(lblStudent, gbc);
        
        cboStudent.setPreferredSize(new Dimension(350, 44));
        cboStudent.setFont(AppTheme.FONT_BODY);
        gbc.insets = new Insets(0, 0, 16, 0);
        contentPanel.add(cboStudent, gbc);
        
        // Username field
        JLabel lblUsername = new JLabel("Tên đăng nhập");
        lblUsername.setFont(AppTheme.FONT_SMALL);
        lblUsername.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        contentPanel.add(lblUsername, gbc);
        
        txtUsername.setPreferredSize(new Dimension(350, 44));
        gbc.insets = new Insets(0, 0, 16, 0);
        contentPanel.add(txtUsername, gbc);
        
        // Password field
        JLabel lblPassword = new JLabel("Mật khẩu");
        lblPassword.setFont(AppTheme.FONT_SMALL);
        lblPassword.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        contentPanel.add(lblPassword, gbc);
        
        txtPassword.setPreferredSize(new Dimension(350, 44));
        gbc.insets = new Insets(0, 0, 16, 0);
        contentPanel.add(txtPassword, gbc);
        
        // Confirm password field
        JLabel lblConfirm = new JLabel("Xác nhận mật khẩu");
        lblConfirm.setFont(AppTheme.FONT_SMALL);
        lblConfirm.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        contentPanel.add(lblConfirm, gbc);
        
        txtConfirmPassword.setPreferredSize(new Dimension(350, 44));
        gbc.insets = new Insets(0, 0, 10, 0);
        contentPanel.add(txtConfirmPassword, gbc);
        
        // Status label
        gbc.insets = new Insets(0, 0, 16, 0);
        contentPanel.add(lblStatus, gbc);
        
        // Register button
        btnRegister.setPreferredSize(new Dimension(350, 46));
        gbc.insets = new Insets(0, 0, 12, 0);
        contentPanel.add(btnRegister, gbc);
        
        // Back button
        btnBack.setPreferredSize(new Dimension(350, 46));
        gbc.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(btnBack, gbc);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Wrapper
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(0, 0, 0, 0));
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        wrapper.add(mainPanel);
        
        setContentPane(wrapper);
        setBackground(new Color(0, 0, 0, 0));
        pack();
        setLocationRelativeTo(null);
        
        // Make window draggable
        final Point[] dragPoint = {null};
        mainPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                dragPoint[0] = e.getPoint();
            }
        });
        mainPanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                Point p = getLocation();
                setLocation(p.x + e.getX() - dragPoint[0].x, p.y + e.getY() - dragPoint[0].y);
            }
        });
    }
    
    /**
     * Thiết lập sự kiện
     */
    private void setupEvents() {
        btnRegister.addActionListener(e -> performRegister());
        btnBack.addActionListener(e -> goBack());
        
        // Enter key
        txtConfirmPassword.addActionListener(e -> performRegister());
    }
    
    /**
     * Load danh sách sinh viên chưa có tài khoản
     */
    private void loadStudentsWithoutAccount() {
        try {
            List<Student> students = studentDAO.findStudentsWithoutAccount();
            cboStudent.removeAllItems();
            
            if (students.isEmpty()) {
                lblStatus.setText("Không có sinh viên nào chưa có tài khoản");
                lblStatus.setForeground(AppTheme.WARNING);
                btnRegister.setEnabled(false);
            } else {
                for (Student student : students) {
                    cboStudent.addItem(student);
                }
            }
        } catch (SQLException e) {
            lblStatus.setText("Lỗi tải danh sách sinh viên");
            lblStatus.setForeground(AppTheme.DANGER);
        }
    }
    
    /**
     * Thực hiện đăng ký
     */
    private void performRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        Student selectedStudent = (Student) cboStudent.getSelectedItem();
        
        // Validate
        if (selectedStudent == null) {
            showError("Vui lòng chọn sinh viên!");
            return;
        }
        
        if (username.isEmpty()) {
            showError("Vui lòng nhập tên đăng nhập!");
            txtUsername.requestFocus();
            return;
        }
        
        if (username.length() < 4) {
            showError("Tên đăng nhập phải có ít nhất 4 ký tự!");
            txtUsername.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            showError("Vui lòng nhập mật khẩu!");
            txtPassword.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            showError("Mật khẩu phải có ít nhất 6 ký tự!");
            txtPassword.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Mật khẩu xác nhận không khớp!");
            txtConfirmPassword.requestFocus();
            return;
        }
        
        try {
            // Check username exists
            if (userDAO.findByUsername(username) != null) {
                showError("Tên đăng nhập đã tồn tại!");
                txtUsername.requestFocus();
                return;
            }
            
            // Create user
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole("USER");
            user.setStudentId(selectedStudent.getId());
            user.setStatus(true);
            
            int userId = userDAO.insert(user);
            if (userId > 0) {
                JOptionPane.showMessageDialog(this,
                    "Đăng ký thành công!\nBạn có thể đăng nhập với tài khoản: " + username,
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                goBack();
            } else {
                showError("Đăng ký thất bại!");
            }
        } catch (SQLException e) {
            showError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Quay lại màn hình đăng nhập
     */
    private void goBack() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
    
    private void showError(String message) {
        lblStatus.setText(message);
        lblStatus.setForeground(AppTheme.DANGER);
    }
}
