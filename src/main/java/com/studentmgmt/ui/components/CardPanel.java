package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel với style card hiện đại
 */
public class CardPanel extends JPanel {
    
    private int radius = AppTheme.RADIUS_LG;
    private boolean hasShadow = true;
    
    public CardPanel() {
        this(new BorderLayout());
    }
    
    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(AppTheme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(
            AppTheme.SPACING_MD, AppTheme.SPACING_MD, 
            AppTheme.SPACING_MD, AppTheme.SPACING_MD
        ));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Shadow
        if (hasShadow) {
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, radius, radius));
        }
        
        // Background
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, radius, radius));
        
        // Border
        g2.setColor(AppTheme.BORDER);
        g2.setStroke(new BasicStroke(1));
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, radius, radius));
        
        g2.dispose();
        super.paintComponent(g);
    }
    
    public void setHasShadow(boolean hasShadow) {
        this.hasShadow = hasShadow;
        repaint();
    }
}
