package com.studentmgmt.ui.components;

import com.studentmgmt.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;

/**
 * JTable với style hiện đại
 */
public class StyledTable extends JTable {
    
    public StyledTable(DefaultTableModel model) {
        super(model);
        init();
    }
    
    private void init() {
        // Basic settings
        setFont(AppTheme.FONT_BODY);
        setRowHeight(44);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        setBackground(AppTheme.SURFACE);
        setSelectionBackground(AppTheme.TABLE_ROW_SELECTED);
        setSelectionForeground(AppTheme.TEXT_PRIMARY);
        
        // Header styling
        JTableHeader header = getTableHeader();
        header.setFont(AppTheme.FONT_HEADING);
        header.setBackground(AppTheme.TABLE_HEADER);
        header.setForeground(AppTheme.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 48));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER));
        header.setReorderingAllowed(false);
        
        // Custom cell renderer
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    c.setBackground(AppTheme.TABLE_ROW_SELECTED);
                    c.setForeground(AppTheme.TEXT_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? AppTheme.SURFACE : AppTheme.BACKGROUND);
                    c.setForeground(AppTheme.TEXT_PRIMARY);
                }
                
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        };
        
        // Apply renderer to all columns
        setDefaultRenderer(Object.class, cellRenderer);
        
        // Enable sorting
        if (getModel() instanceof DefaultTableModel) {
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) getModel());
            setRowSorter(sorter);
        }
    }
    
    /**
     * Wrap table trong ScrollPane với style
     */
    public JScrollPane wrapInScrollPane() {
        JScrollPane scrollPane = new JScrollPane(this);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1));
        scrollPane.getViewport().setBackground(AppTheme.SURFACE);
        return scrollPane;
    }
}
