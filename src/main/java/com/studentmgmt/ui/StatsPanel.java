package com.studentmgmt.ui;

import com.studentmgmt.dao.StatisticsDAO;
import com.studentmgmt.ui.theme.AppTheme;
import com.studentmgmt.ui.components.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

/**
 * Panel thống kê
 */
public class StatsPanel extends JPanel {
    
    private final StatisticsDAO statisticsDAO;
    
    // Summary labels
    private JLabel lblTotalStudents;
    private JLabel lblTotalClasses;
    private JLabel lblTotalCourses;
    private JLabel lblTotalEnrollments;
    
    // Tables
    private JTable tableStudentsByClass;
    private DefaultTableModel modelStudentsByClass;
    private JTable tableEnrollmentsByCourse;
    private DefaultTableModel modelEnrollmentsByCourse;
    
    // Chart panels
    private ChartPanel chartStudentsByClass;
    private ChartPanel chartEnrollmentsByCourse;
    
    // Buttons
    private RoundedButton btnRefresh;
    
    // Stat cards
    private StatCard cardStudents;
    private StatCard cardClasses;
    private StatCard cardCourses;
    private StatCard cardEnrollments;
    
    public StatsPanel() {
        this.statisticsDAO = new StatisticsDAO();
        
        initComponents();
        setupLayout();
        setupEvents();
        refreshData();
    }
    
    /**
     * Khởi tạo các components
     */
    private void initComponents() {
        // Stat cards
        cardStudents = new StatCard("👥", "Sinh viên đang học", "0", AppTheme.PRIMARY);
        cardClasses = new StatCard("🏫", "Lớp hoạt động", "0", AppTheme.SUCCESS);
        cardCourses = new StatCard("📚", "Môn học", "0", AppTheme.WARNING);
        cardEnrollments = new StatCard("📝", "Lượt đăng ký", "0", AppTheme.INFO);
        
        // Keep labels for data binding
        lblTotalStudents = new JLabel("0");
        lblTotalClasses = new JLabel("0");
        lblTotalCourses = new JLabel("0");
        lblTotalEnrollments = new JLabel("0");
        
        // Tables
        String[] columnsStudents = {"Lớp", "Số sinh viên"};
        modelStudentsByClass = new DefaultTableModel(columnsStudents, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableStudentsByClass = new JTable(modelStudentsByClass);
        
        String[] columnsEnrollments = {"Môn học", "Số lượt đăng ký"};
        modelEnrollmentsByCourse = new DefaultTableModel(columnsEnrollments, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableEnrollmentsByCourse = new JTable(modelEnrollmentsByCourse);
        
        // Button
        btnRefresh = RoundedButton.primary("Làm mới thống kê");
    }
    
    /**
     * Thiết lập layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BACKGROUND);
        
        // Top panel - Summary Cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.add(cardStudents);
        summaryPanel.add(cardClasses);
        summaryPanel.add(cardCourses);
        summaryPanel.add(cardEnrollments);
        
        add(summaryPanel, BorderLayout.NORTH);
        
        // Center panel - Charts and Tables
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        centerPanel.setOpaque(false);
        
        // Left - Students by class
        CardPanel leftCard = new CardPanel(new BorderLayout(0, 12));
        JLabel lblLeftTitle = new JLabel("Số sinh viên theo lớp");
        lblLeftTitle.setFont(AppTheme.FONT_HEADING);
        lblLeftTitle.setForeground(AppTheme.TEXT_PRIMARY);
        leftCard.add(lblLeftTitle, BorderLayout.NORTH);
        
        JTabbedPane leftTabs = new JTabbedPane();
        JScrollPane scrollLeft = new JScrollPane(tableStudentsByClass);
        scrollLeft.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        leftTabs.addTab("Bảng", scrollLeft);
        chartStudentsByClass = new ChartPanel(null);
        chartStudentsByClass.setBackground(AppTheme.SURFACE);
        leftTabs.addTab("Biểu đồ", chartStudentsByClass);
        leftCard.add(leftTabs, BorderLayout.CENTER);
        
        centerPanel.add(leftCard);
        
        // Right - Enrollments by course
        CardPanel rightCard = new CardPanel(new BorderLayout(0, 12));
        JLabel lblRightTitle = new JLabel("Số lượt đăng ký theo môn");
        lblRightTitle.setFont(AppTheme.FONT_HEADING);
        lblRightTitle.setForeground(AppTheme.TEXT_PRIMARY);
        rightCard.add(lblRightTitle, BorderLayout.NORTH);
        
        JTabbedPane rightTabs = new JTabbedPane();
        JScrollPane scrollRight = new JScrollPane(tableEnrollmentsByCourse);
        scrollRight.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        rightTabs.addTab("Bảng", scrollRight);
        chartEnrollmentsByCourse = new ChartPanel(null);
        chartEnrollmentsByCourse.setBackground(AppTheme.SURFACE);
        rightTabs.addTab("Biểu đồ", chartEnrollmentsByCourse);
        rightCard.add(rightTabs, BorderLayout.CENTER);
        
        centerPanel.add(rightCard);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel - Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Thiết lập sự kiện
     */
    private void setupEvents() {
        btnRefresh.addActionListener(e -> refreshData());
    }
    
    /**
     * Làm mới dữ liệu
     */
    public void refreshData() {
        try {
            // Load summary
            int students = statisticsDAO.getTotalActiveStudents();
            int classes = statisticsDAO.getTotalActiveClasses();
            int courses = statisticsDAO.getTotalActiveCourses();
            int enrollments = statisticsDAO.getTotalEnrollments();
            
            cardStudents.setValue(String.valueOf(students));
            cardClasses.setValue(String.valueOf(classes));
            cardCourses.setValue(String.valueOf(courses));
            cardEnrollments.setValue(String.valueOf(enrollments));
            
            // Load students by class
            Map<String, Integer> studentsByClass = statisticsDAO.countStudentsByClass();
            loadStudentsByClassTable(studentsByClass);
            createStudentsByClassChart(studentsByClass);
            
            // Load enrollments by course
            Map<String, Integer> enrollmentsByCourse = statisticsDAO.countEnrollmentsByCourse();
            loadEnrollmentsByCourseTable(enrollmentsByCourse);
            createEnrollmentsByCourseChart(enrollmentsByCourse);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải dữ liệu thống kê: " + e.getMessage(),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Load dữ liệu sinh viên theo lớp vào bảng
     */
    private void loadStudentsByClassTable(Map<String, Integer> data) {
        modelStudentsByClass.setRowCount(0);
        int total = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            modelStudentsByClass.addRow(new Object[]{entry.getKey(), entry.getValue()});
            total += entry.getValue();
        }
        modelStudentsByClass.addRow(new Object[]{"TỔNG CỘNG", total});
    }
    
    /**
     * Load dữ liệu đăng ký theo môn vào bảng
     */
    private void loadEnrollmentsByCourseTable(Map<String, Integer> data) {
        modelEnrollmentsByCourse.setRowCount(0);
        int total = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            modelEnrollmentsByCourse.addRow(new Object[]{entry.getKey(), entry.getValue()});
            total += entry.getValue();
        }
        modelEnrollmentsByCourse.addRow(new Object[]{"TỔNG CỘNG", total});
    }
    
    /**
     * Tạo biểu đồ sinh viên theo lớp
     */
    private void createStudentsByClassChart(Map<String, Integer> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), "Sinh viên", entry.getKey());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Số sinh viên theo lớp",
            "Lớp",
            "Số sinh viên",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );
        
        chartStudentsByClass.setChart(chart);
    }
    
    /**
     * Tạo biểu đồ đăng ký theo môn
     */
    private void createEnrollmentsByCourseChart(Map<String, Integer> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), "Đăng ký", entry.getKey());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Số lượt đăng ký theo môn",
            "Môn học",
            "Số lượt đăng ký",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );
        
        chartEnrollmentsByCourse.setChart(chart);
    }
}
