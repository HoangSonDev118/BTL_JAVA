package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Button với góc bo tròn và hiệu ứng hover
 */
public class RoundedButton extends JButton {
    
    private Color backgroundColor;
    private Color hoverColor;
    private Color pressedColor;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int radius = AppTheme.RADIUS_MD;
    
    public RoundedButton(String text) {
        this(text, AppTheme.PRIMARY);
    }
    
    public RoundedButton(String text, Color bgColor) {
        super(text);
        this.backgroundColor = bgColor;
        this.hoverColor = darken(bgColor, 0.1f);
        this.pressedColor = darken(bgColor, 0.2f);
        
        init();
    }
    
    private void init() {
        setFont(AppTheme.FONT_BUTTON);
        setForeground(AppTheme.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 40));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Determine background color
        Color bg = backgroundColor;
        if (!isEnabled()) {
            bg = AppTheme.TEXT_MUTED;
        } else if (isPressed) {
            bg = pressedColor;
        } else if (isHovered) {
            bg = hoverColor;
        }
        
        // Draw rounded background
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
        
        // Draw text
        g2.setColor(getForeground());
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), x, y);
        
        g2.dispose();
    }
    
    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        this.hoverColor = darken(color, 0.1f);
        this.pressedColor = darken(color, 0.2f);
        repaint();
    }
    
    private Color darken(Color color, float factor) {
        return new Color(
            Math.max(0, (int) (color.getRed() * (1 - factor))),
            Math.max(0, (int) (color.getGreen() * (1 - factor))),
            Math.max(0, (int) (color.getBlue() * (1 - factor)))
        );
    }
    
    // Factory methods cho các loại button phổ biến
    public static RoundedButton primary(String text) {
        return new RoundedButton(text, AppTheme.PRIMARY);
    }
    
    public static RoundedButton success(String text) {
        return new RoundedButton(text, AppTheme.SUCCESS);
    }
    
    public static RoundedButton danger(String text) {
        return new RoundedButton(text, AppTheme.DANGER);
    }
    
    public static RoundedButton warning(String text) {
        return new RoundedButton(text, AppTheme.WARNING);
    }
    
    public static RoundedButton secondary(String text) {
        RoundedButton btn = new RoundedButton(text, AppTheme.BORDER);
        btn.setForeground(AppTheme.TEXT_PRIMARY);
        return btn;
    }
}
