package com.studentmgmt.ui;

import com.studentmgmt.model.User;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.SidebarPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Frame chính của ứng dụng - Thiết kế hiện đại với Sidebar
 */
public class MainFrame extends JFrame {
    
    private final User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private SidebarPanel sidebar;
    private JLabel lblPageTitle;
    
    // Các panel chức năng
    private StudentPanel studentPanel;
    private ClassPanel classPanel;
    private CoursePanel coursePanel;
    private EnrollmentPanel enrollmentPanel;
    private StatsPanel statsPanel;
    private UserPanel userPanel;
    
    // Tên các card
    private static final String STUDENT_CARD = "STUDENT";
    private static final String CLASS_CARD = "CLASS";
    private static final String COURSE_CARD = "COURSE";
    private static final String ENROLLMENT_CARD = "ENROLLMENT";
    private static final String STATS_CARD = "STATS";
    private static final String USER_CARD = "USER";
    
    public MainFrame(User user) {
        this.currentUser = user;
        AppTheme.apply();
        initComponents();
        setupLayout();
        setupEvents();
        
        // Hiển thị panel mặc định
        showPanel(STUDENT_CARD, "Quản lý Sinh viên");
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        setTitle("Student Manager - " + currentUser.getUsername());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1400, 800);
        setMinimumSize(new Dimension(1200, 700));
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BACKGROUND);
        
        // Khởi tạo các panel
        studentPanel = new StudentPanel(currentUser);
        classPanel = new ClassPanel(currentUser);
        coursePanel = new CoursePanel(currentUser);
        enrollmentPanel = new EnrollmentPanel(currentUser);
        statsPanel = new StatsPanel();
        if (currentUser.isAdmin()) {
            userPanel = new UserPanel(currentUser);
        }
        
        // Sidebar
        sidebar = new SidebarPanel();
        sidebar.setUserInfo(currentUser.getUsername(), 
            currentUser.isAdmin() ? "Quản trị viên" : "Người dùng");
    }
    
    /**
     * Thiết lập layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Sidebar menu items
        sidebar.addItem("👥", "Sinh viên", () -> showPanel(STUDENT_CARD, "Quản lý Sinh viên"));
        sidebar.addItem("🏫", "Lớp học", () -> showPanel(CLASS_CARD, "Quản lý Lớp học"));
        sidebar.addItem("📚", "Môn học", () -> showPanel(COURSE_CARD, "Quản lý Môn học"));
        sidebar.addItem("📝", "Đăng ký môn", () -> showPanel(ENROLLMENT_CARD, "Đăng ký Môn học"));
        sidebar.addSeparator();
        sidebar.addItem("📊", "Thống kê", () -> {
            showPanel(STATS_CARD, "Thống kê");
            statsPanel.refreshData();
        });
        
        // Menu quản lý user chỉ dành cho Admin
        if (currentUser.isAdmin()) {
            sidebar.addSeparator();
            sidebar.addItem("👤", "Quản lý User", () -> {
                showPanel(USER_CARD, "Quản lý Tài khoản");
                userPanel.refreshData();
            });
        }
        
        sidebar.addSeparator();
        sidebar.addItem("🔄", "Làm mới", () -> refreshAllPanels());
        sidebar.addItem("🚪", "Đăng xuất", () -> logout());
        
        add(sidebar, BorderLayout.WEST);
        
        // Main content area
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(AppTheme.BACKGROUND);
        
        // Header bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(AppTheme.SURFACE);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER),
            BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));
        
        lblPageTitle = new JLabel("Quản lý Sinh viên");
        lblPageTitle.setFont(AppTheme.FONT_SUBTITLE);
        lblPageTitle.setForeground(AppTheme.TEXT_PRIMARY);
        headerBar.add(lblPageTitle, BorderLayout.WEST);
        
        // User info in header
        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userInfo.setOpaque(false);
        
        JLabel lblUserIcon = new JLabel("👤");
        lblUserIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        
        JLabel lblUserName = new JLabel(currentUser.getUsername());
        lblUserName.setFont(AppTheme.FONT_BODY);
        lblUserName.setForeground(AppTheme.TEXT_PRIMARY);
        
        JLabel lblUserRole = new JLabel(currentUser.isAdmin() ? "ADMIN" : "USER");
        lblUserRole.setFont(AppTheme.FONT_SMALL);
        lblUserRole.setForeground(AppTheme.WHITE);
        lblUserRole.setOpaque(true);
        lblUserRole.setBackground(currentUser.isAdmin() ? AppTheme.PRIMARY : AppTheme.SUCCESS);
        lblUserRole.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        
        userInfo.add(lblUserIcon);
        userInfo.add(lblUserName);
        userInfo.add(lblUserRole);
        headerBar.add(userInfo, BorderLayout.EAST);
        
        mainArea.add(headerBar, BorderLayout.NORTH);
        
        // Content panel with padding
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(AppTheme.BACKGROUND);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        
        // Thêm các panel vào content panel
        contentPanel.add(studentPanel, STUDENT_CARD);
        contentPanel.add(classPanel, CLASS_CARD);
        contentPanel.add(coursePanel, COURSE_CARD);
        contentPanel.add(enrollmentPanel, ENROLLMENT_CARD);
        contentPanel.add(statsPanel, STATS_CARD);
        if (currentUser.isAdmin()) {
            contentPanel.add(userPanel, USER_CARD);
        }
        
        contentWrapper.add(contentPanel, BorderLayout.CENTER);
        mainArea.add(contentWrapper, BorderLayout.CENTER);
        
        add(mainArea, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
    }
    
    /**
     * Thiết lập sự kiện
     */
    private void setupEvents() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }
    
    /**
     * Hiển thị panel theo tên và cập nhật title
     */
    private void showPanel(String panelName, String title) {
        cardLayout.show(contentPanel, panelName);
        lblPageTitle.setText(title);
    }
    
    /**
     * Làm mới tất cả các panel
     */
    private void refreshAllPanels() {
        studentPanel.refreshData();
        classPanel.refreshData();
        coursePanel.refreshData();
        enrollmentPanel.refreshData();
        statsPanel.refreshData();
        if (currentUser.isAdmin() && userPanel != null) {
            userPanel.refreshData();
        }
        JOptionPane.showMessageDialog(this, "Đã làm mới dữ liệu!", 
                                      "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Đăng xuất
     */
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn đăng xuất?",
            "Xác nhận đăng xuất",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
    
    /**
     * Xác nhận thoát
     */
    private void confirmExit() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn thoát chương trình?",
            "Xác nhận thoát",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    /**
     * Hiển thị thông tin về ứng dụng
     */
    private void showAbout() {
        String message = """
            HỆ THỐNG QUẢN LÝ SINH VIÊN
            Phiên bản: 1.0.0
            
            Chức năng:
            - Quản lý sinh viên, lớp học, môn học
            - Đăng ký môn học cho sinh viên
            - Thống kê và xuất báo cáo Excel
            
            Công nghệ: Java SE 17, Swing, JDBC, MySQL
            
            © 2024 - Bài tập lớn Java
            """;
        
        JOptionPane.showMessageDialog(this, message, "Giới thiệu", 
                                      JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Lấy user hiện tại
     */
    public User getCurrentUser() {
        return currentUser;
    }
}
