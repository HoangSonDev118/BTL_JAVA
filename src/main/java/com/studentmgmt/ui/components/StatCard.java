package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Card hiển thị thống kê với icon và số liệu
 */
public class StatCard extends JPanel {
    
    private String title;
    private String value;
    private String icon;
    private Color accentColor;
    private int radius = AppTheme.RADIUS_LG;
    
    public StatCard(String icon, String title, String value, Color accentColor) {
        this.icon = icon;
        this.title = title;
        this.value = value;
        this.accentColor = accentColor;
        
        setOpaque(false);
        setPreferredSize(new Dimension(200, 100));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Shadow
        g2.setColor(new Color(0, 0, 0, 8));
        g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, radius, radius));
        
        // Background
        g2.setColor(AppTheme.SURFACE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, radius, radius));
        
        // Left accent bar
        g2.setColor(accentColor);
        g2.fillRoundRect(0, 0, 4, getHeight() - 4, 4, 4);
        
        // Icon background
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30));
        g2.fillRoundRect(20, 20, 44, 44, 10, 10);
        
        // Icon
        g2.setColor(accentColor);
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        FontMetrics fmIcon = g2.getFontMetrics();
        int iconX = 20 + (44 - fmIcon.stringWidth(icon)) / 2;
        g2.drawString(icon, iconX, 50);
        
        // Value
        g2.setColor(AppTheme.TEXT_PRIMARY);
        g2.setFont(AppTheme.FONT_TITLE);
        g2.drawString(value, 80, 42);
        
        // Title
        g2.setColor(AppTheme.TEXT_SECONDARY);
        g2.setFont(AppTheme.FONT_SMALL);
        g2.drawString(title, 80, 60);
        
        g2.dispose();
    }
    
    public void setValue(String value) {
        this.value = value;
        repaint();
    }
    
    public void setTitle(String title) {
        this.title = title;
        repaint();
    }
}
