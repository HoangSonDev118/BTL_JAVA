package com.studentmgmt;

import com.studentmgmt.ui.LoginFrame;

import javax.swing.*;

/**
 * Lớp chính khởi động ứng dụng
 */
public class App {
    
    public static void main(String[] args) {
        // Thiết lập Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Không thể thiết lập Look and Feel: " + e.getMessage());
        }
        
        // Khởi động ứng dụng trên EDT
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
