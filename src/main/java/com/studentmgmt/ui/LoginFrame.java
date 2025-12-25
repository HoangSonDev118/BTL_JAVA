package com.studentmgmt.ui;

import com.studentmgmt.dao.UserDAO;
import com.studentmgmt.model.User;
import com.studentmgmt.util.DBConnection;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.RoundedButton;
import com.studentmgmt.ui.components.RoundedTextField;
import com.studentmgmt.ui.components.RoundedPasswordField;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Frame đăng nhập hệ thống - Thiết kế hiện đại
 */
public class LoginFrame extends JFrame {
    
    private RoundedTextField txtUsername;
    private RoundedPasswordField txtPassword;
    private RoundedButton btnLogin;
    private JLabel lblStatus;
    
    private final UserDAO userDAO;
    
    public LoginFrame() {
        AppTheme.apply();
        userDAO = new UserDAO();
        initComponents();
        setupLayout();
        setupEvents();
        checkDatabaseConnection();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        setTitle("Đăng nhập - Student Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setUndecorated(true);
        
        txtUsername = new RoundedTextField("Nhập tên đăng nhập");
        txtPassword = new RoundedPasswordField("Nhập mật khẩu");
        btnLogin = RoundedButton.primary("Đăng nhập");
        lblStatus = new JLabel(" ");
        lblStatus.setForeground(AppTheme.DANGER);
        lblStatus.setFont(AppTheme.FONT_SMALL);
    }
    
    /**
     * Thiết lập layout
     */
    private void setupLayout() {
        // Main container với 2 phần: Left (branding) + Right (form)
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
        mainPanel.setPreferredSize(new Dimension(800, 600));
        
        // Left panel - Branding
        JPanel leftPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, AppTheme.PRIMARY_DARK,
                    0, getHeight(), AppTheme.PRIMARY
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 0));
                g2.dispose();
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(350, 600));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(60, 40, 60, 40));
        
        // Branding content
        JPanel brandingContent = new JPanel();
        brandingContent.setLayout(new BoxLayout(brandingContent, BoxLayout.Y_AXIS));
        brandingContent.setOpaque(false);
        
        JLabel lblIcon = new JLabel("🎓");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcon.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblBrand = new JLabel("Student Manager");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblBrand.setForeground(AppTheme.WHITE);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblTagline = new JLabel("<html>Hệ thống quản lý sinh viên<br/>hiện đại và dễ sử dụng</html>");
        lblTagline.setFont(AppTheme.FONT_BODY);
        lblTagline.setForeground(new Color(255, 255, 255, 200));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        brandingContent.add(lblIcon);
        brandingContent.add(Box.createVerticalStrut(20));
        brandingContent.add(lblBrand);
        brandingContent.add(Box.createVerticalStrut(10));
        brandingContent.add(lblTagline);
        brandingContent.add(Box.createVerticalGlue());
        
        // Features list
        String[] features = {"✓ Quản lý sinh viên", "✓ Quản lý lớp học", "✓ Đăng ký môn học", "✓ Thống kê báo cáo"};
        for (String feature : features) {
            JLabel lblFeature = new JLabel(feature);
            lblFeature.setFont(AppTheme.FONT_SMALL);
            lblFeature.setForeground(new Color(255, 255, 255, 180));
            lblFeature.setAlignmentX(Component.LEFT_ALIGNMENT);
            brandingContent.add(Box.createVerticalStrut(8));
            brandingContent.add(lblFeature);
        }
        
        leftPanel.add(brandingContent, BorderLayout.CENTER);
        
        // Right panel - Login form
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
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
                System.exit(0);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnClose.setForeground(AppTheme.DANGER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnClose.setForeground(AppTheme.TEXT_MUTED);
            }
        });
        topBar.add(btnClose);
        gbc.insets = new Insets(0, 0, 10, 0);
        rightPanel.add(topBar, gbc);
        
        // Title
        JLabel lblTitle = new JLabel("Đăng nhập");
        lblTitle.setFont(AppTheme.FONT_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        gbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(lblTitle, gbc);
        
        JLabel lblSubtitle = new JLabel("Chào mừng bạn trở lại!");
        lblSubtitle.setFont(AppTheme.FONT_BODY);
        lblSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(lblSubtitle, gbc);
        
        // Username field
        JLabel lblUsername = new JLabel("Tên đăng nhập");
        lblUsername.setFont(AppTheme.FONT_SMALL);
        lblUsername.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(lblUsername, gbc);
        
        txtUsername.setPreferredSize(new Dimension(280, 44));
        gbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(txtUsername, gbc);
        
        // Password field
        JLabel lblPassword = new JLabel("Mật khẩu");
        lblPassword.setFont(AppTheme.FONT_SMALL);
        lblPassword.setForeground(AppTheme.TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(lblPassword, gbc);
        
        txtPassword.setPreferredSize(new Dimension(280, 44));
        gbc.insets = new Insets(0, 0, 10, 0);
        rightPanel.add(txtPassword, gbc);
        
        // Status label
        gbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(lblStatus, gbc);
        
        // Login button
        btnLogin.setPreferredSize(new Dimension(280, 46));
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(btnLogin, gbc);
        
        // Register link
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setOpaque(false);
        JLabel lblNoAccount = new JLabel("Chưa có tài khoản?");
        lblNoAccount.setFont(AppTheme.FONT_SMALL);
        lblNoAccount.setForeground(AppTheme.TEXT_SECONDARY);
        JLabel lblRegister = new JLabel("<html><u>Đăng ký ngay</u></html>");
        lblRegister.setFont(AppTheme.FONT_SMALL);
        lblRegister.setForeground(AppTheme.PRIMARY);
        lblRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblRegister.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                openRegisterFrame();
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                lblRegister.setForeground(AppTheme.PRIMARY.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                lblRegister.setForeground(AppTheme.PRIMARY);
            }
        });
        registerPanel.add(lblNoAccount);
        registerPanel.add(lblRegister);
        // Thêm khoảng trống để link không bị che/mất
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(registerPanel, gbc);
        
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);
        
        // Wrapper for shadow effect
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
        btnLogin.addActionListener(e -> performLogin());
        
        // Enter key để đăng nhập
        txtPassword.addActionListener(e -> performLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        
        // Escape key để thoát
        getRootPane().registerKeyboardAction(
            e -> System.exit(0),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        getRootPane().setDefaultButton(btnLogin);
    }
    
    /**
     * Kiểm tra kết nối database
     */
    private void checkDatabaseConnection() {
        if (!DBConnection.testConnection()) {
            lblStatus.setText("Không thể kết nối database!");
            btnLogin.setEnabled(false);
            JOptionPane.showMessageDialog(this,
                "Không thể kết nối đến database.\n" +
                "Vui lòng kiểm tra:\n" +
                "1. MySQL Server đang chạy\n" +
                "2. Cấu hình trong db.properties đúng\n" +
                "3. Database student_management đã được tạo",
                "Lỗi kết nối",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Thực hiện đăng nhập
     */
    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty()) {
            lblStatus.setText("Vui lòng nhập tên đăng nhập!");
            txtUsername.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            lblStatus.setText("Vui lòng nhập mật khẩu!");
            txtPassword.requestFocus();
            return;
        }
        
        lblStatus.setText("Đang đăng nhập...");
        btnLogin.setEnabled(false);
        
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.authenticate(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        lblStatus.setText("Đăng nhập thành công!");
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                            MainFrame mainFrame = new MainFrame(user);
                            mainFrame.setVisible(true);
                        }); 
                    } else {
                        lblStatus.setText("Sai tên đăng nhập hoặc mật khẩu!");
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception e) {
                    lblStatus.setText("Lỗi đăng nhập: " + e.getMessage());
                    btnLogin.setEnabled(true);
                }
            }
        };
        worker.execute();
    }
    
    /**
     * Mở form đăng ký tài khoản
     */
    private void openRegisterFrame() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            RegisterFrame registerFrame = new RegisterFrame();
            registerFrame.setVisible(true);
        });
    }
}
