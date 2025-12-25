package com.studentmgmt.ui.theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

/**
 * Theme chính của ứng dụng - Thiết kế hiện đại, tối giản
 */
public class AppTheme {
    
    // Color Palette - Tông màu xanh dương chuyên nghiệp
    public static final Color PRIMARY = new Color(37, 99, 235);        // Blue-600
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);   // Blue-700
    public static final Color PRIMARY_LIGHT = new Color(59, 130, 246); // Blue-500
    
    public static final Color SUCCESS = new Color(34, 197, 94);        // Green-500
    public static final Color WARNING = new Color(245, 158, 11);       // Amber-500
    public static final Color DANGER = new Color(239, 68, 68);         // Red-500
    public static final Color INFO = new Color(6, 182, 212);           // Cyan-500
    
    // Neutral Colors
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color BACKGROUND = new Color(248, 250, 252);   // Slate-50
    public static final Color SURFACE = new Color(255, 255, 255);      // White
    public static final Color BORDER = new Color(226, 232, 240);       // Slate-200
    public static final Color BORDER_LIGHT = new Color(241, 245, 249); // Slate-100
    
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);    // Slate-900
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // Slate-500
    public static final Color TEXT_MUTED = new Color(148, 163, 184);   // Slate-400
    
    // Sidebar Colors
    public static final Color SIDEBAR_BG = new Color(30, 41, 59);      // Slate-800
    public static final Color SIDEBAR_HOVER = new Color(51, 65, 85);   // Slate-700
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235); // Blue-600
    public static final Color SIDEBAR_TEXT = new Color(226, 232, 240); // Slate-200
    
    // Table Colors
    public static final Color TABLE_HEADER = new Color(241, 245, 249); // Slate-100
    public static final Color TABLE_ROW_HOVER = new Color(248, 250, 252); // Slate-50
    public static final Color TABLE_ROW_SELECTED = new Color(219, 234, 254); // Blue-100
    
    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    
    // Spacing
    public static final int SPACING_XS = 4;
    public static final int SPACING_SM = 8;
    public static final int SPACING_MD = 16;
    public static final int SPACING_LG = 24;
    public static final int SPACING_XL = 32;
    
    // Border Radius
    public static final int RADIUS_SM = 4;
    public static final int RADIUS_MD = 8;
    public static final int RADIUS_LG = 12;
    
    /**
     * Áp dụng theme cho toàn bộ ứng dụng
     */
    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Set default font
        setUIFont(new FontUIResource(FONT_BODY));
        
        // Customize UI defaults
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        
        // Button
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        
        // TextField
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", PRIMARY);
        UIManager.put("TextField.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("TextField.selectionForeground", WHITE);
        
        // ComboBox
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", WHITE);
        
        // Table
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", TABLE_ROW_SELECTED);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", TABLE_HEADER);
        UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
        UIManager.put("TableHeader.font", FONT_HEADING);
        
        // ScrollPane
        UIManager.put("ScrollPane.background", SURFACE);
        UIManager.put("ScrollBar.thumb", new Color(203, 213, 225));
        UIManager.put("ScrollBar.track", SURFACE);
        
        // Menu
        UIManager.put("Menu.background", SURFACE);
        UIManager.put("Menu.foreground", TEXT_PRIMARY);
        UIManager.put("Menu.selectionBackground", PRIMARY);
        UIManager.put("Menu.selectionForeground", WHITE);
        UIManager.put("MenuItem.background", SURFACE);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.selectionBackground", PRIMARY);
        UIManager.put("MenuItem.selectionForeground", WHITE);
        
        // TabbedPane
        UIManager.put("TabbedPane.selected", PRIMARY);
        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
    }
    
    /**
     * Set font cho toàn bộ UI
     */
    private static void setUIFont(FontUIResource font) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, font);
            }
        }
    }
    
    /**
     * Tạo border mặc định
     */
    public static Border createBorder() {
        return BorderFactory.createLineBorder(BORDER, 1);
    }
    
    /**
     * Tạo empty border với padding
     */
    public static Border createPadding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }
    
    /**
     * Tạo compound border với padding và line
     */
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(SPACING_MD, SPACING_MD, SPACING_MD, SPACING_MD)
        );
    }
}
