package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Sidebar navigation panel với style hiện đại
 */
public class SidebarPanel extends JPanel {
    
    private List<SidebarItem> items = new ArrayList<>();
    private SidebarItem activeItem = null;
    private JPanel itemsPanel;
    private JLabel lblUserInfo;
    private JLabel lblRole;
    
    public SidebarPanel() {
        init();
    }
    
    private void init() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.SIDEBAR_BG);
        setPreferredSize(new Dimension(240, 0));
        
        // Header with logo
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppTheme.SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        
        JLabel lblLogo = new JLabel("Student Manager");
        lblLogo.setFont(AppTheme.FONT_SUBTITLE);
        lblLogo.setForeground(AppTheme.WHITE);
        headerPanel.add(lblLogo, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Items panel
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(AppTheme.SIDEBAR_BG);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        
        add(itemsPanel, BorderLayout.CENTER);
        
        // Footer with user info
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(AppTheme.SIDEBAR_BG);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 24, 20));
        
        JPanel userPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        userPanel.setBackground(AppTheme.SIDEBAR_BG);
        
        lblUserInfo = new JLabel("Guest");
        lblUserInfo.setFont(AppTheme.FONT_BODY);
        lblUserInfo.setForeground(AppTheme.WHITE);
        
        lblRole = new JLabel("USER");
        lblRole.setFont(AppTheme.FONT_SMALL);
        lblRole.setForeground(AppTheme.TEXT_MUTED);
        
        userPanel.add(lblUserInfo);
        userPanel.add(lblRole);
        
        footerPanel.add(userPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Thêm menu item
     */
    public void addItem(String icon, String text, Runnable action) {
        SidebarItem item = new SidebarItem(icon, text, action);
        items.add(item);
        itemsPanel.add(item);
        itemsPanel.add(Box.createVerticalStrut(4));
        
        if (activeItem == null) {
            setActiveItem(item);
        }
    }
    
    /**
     * Thêm separator
     */
    public void addSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.SIDEBAR_HOVER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        itemsPanel.add(Box.createVerticalStrut(12));
        itemsPanel.add(sep);
        itemsPanel.add(Box.createVerticalStrut(12));
    }
    
    /**
     * Set active item
     */
    public void setActiveItem(SidebarItem item) {
        if (activeItem != null) {
            activeItem.setActive(false);
        }
        activeItem = item;
        if (activeItem != null) {
            activeItem.setActive(true);
        }
    }
    
    /**
     * Set user info
     */
    public void setUserInfo(String username, String role) {
        lblUserInfo.setText(username);
        lblRole.setText(role);
    }
    
    /**
     * Sidebar menu item
     */
    public class SidebarItem extends JPanel {
        private String icon;
        private String text;
        private Runnable action;
        private boolean isActive = false;
        private boolean isHovered = false;
        
        public SidebarItem(String icon, String text, Runnable action) {
            this.icon = icon;
            this.text = text;
            this.action = action;
            init();
        }
        
        private void init() {
            setLayout(new BorderLayout());
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(200, 44));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
                
                @Override
                public void mouseClicked(MouseEvent e) {
                    setActiveItem(SidebarItem.this);
                    if (action != null) {
                        action.run();
                    }
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Background
            if (isActive) {
                g2.setColor(AppTheme.SIDEBAR_ACTIVE);
            } else if (isHovered) {
                g2.setColor(AppTheme.SIDEBAR_HOVER);
            } else {
                g2.setColor(AppTheme.SIDEBAR_BG);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            
            // Icon
            g2.setColor(isActive ? AppTheme.WHITE : AppTheme.SIDEBAR_TEXT);
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            g2.drawString(icon, 16, 28);
            
            // Text
            g2.setFont(AppTheme.FONT_BODY);
            g2.drawString(text, 44, 28);
            
            g2.dispose();
        }
        
        public void setActive(boolean active) {
            this.isActive = active;
            repaint();
        }
    }
}
