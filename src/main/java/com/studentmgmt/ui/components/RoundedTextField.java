package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * TextField với góc bo tròn và placeholder
 */
public class RoundedTextField extends JTextField {
    
    private String placeholder = "";
    private boolean isFocused = false;
    private int radius = AppTheme.RADIUS_MD;
    
    public RoundedTextField() {
        this(20);
    }
    
    public RoundedTextField(int columns) {
        super(columns);
        init();
    }
    
    public RoundedTextField(String placeholder) {
        this(20);
        this.placeholder = placeholder;
    }
    
    private void init() {
        setOpaque(false);
        setFont(AppTheme.FONT_BODY);
        setForeground(AppTheme.TEXT_PRIMARY);
        setCaretColor(AppTheme.PRIMARY);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setPreferredSize(new Dimension(200, 42));
        
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        g2.setColor(AppTheme.SURFACE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
        
        // Draw border
        g2.setColor(isFocused ? AppTheme.PRIMARY : AppTheme.BORDER);
        g2.setStroke(new BasicStroke(isFocused ? 2 : 1));
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
        
        g2.dispose();
        
        super.paintComponent(g);
        
        // Draw placeholder
        if (getText().isEmpty() && !isFocused && !placeholder.isEmpty()) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setColor(AppTheme.TEXT_MUTED);
            g2d.setFont(getFont());
            FontMetrics fm = g2d.getFontMetrics();
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2d.drawString(placeholder, getInsets().left, y);
            g2d.dispose();
        }
    }
    
    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }
    
    public String getPlaceholder() {
        return placeholder;
    }
}
