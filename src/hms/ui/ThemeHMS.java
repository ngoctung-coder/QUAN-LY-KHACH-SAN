package hms.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Hệ thống giao diện Khách sạn Sang trọng (Navy + Vàng Gold + Nền sáng dịu) thuần Java Swing.
 */
public final class ThemeHMS {
    public static final Color NAVY_DARK   = new Color(27, 38, 59);    // #1B263B
    public static final Color NAVY_MID    = new Color(41, 58, 90);    // #293A5A
    public static final Color GOLD        = new Color(197, 155, 39);  // #C59B27
    public static final Color GOLD_LIGHT  = new Color(245, 236, 204); // #F5ECCC
    public static final Color BG_LIGHT    = new Color(248, 249, 250); // #F8F9FA
    public static final Color BG_WHITE    = Color.WHITE;
    public static final Color TEXT_DARK   = new Color(30, 41, 59);    // #1E293B
    public static final Color BORDER_GRAY = new Color(222, 226, 230); // #DEE2E6
    public static final Color ROW_ALT     = new Color(243, 245, 248);

    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 16);

    private ThemeHMS() {}

    public static void setupGlobalUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG_LIGHT);
        UIManager.put("OptionPane.background", BG_LIGHT);
        UIManager.put("Label.font", FONT_REGULAR);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT_REGULAR);
        UIManager.put("ComboBox.font", FONT_REGULAR);
        UIManager.put("Table.font", FONT_REGULAR);
        UIManager.put("Table.foreground", TEXT_DARK);
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", NAVY_DARK);
        UIManager.put("Table.gridColor", BORDER_GRAY);
        UIManager.put("TabbedPane.font", FONT_BOLD);
        UIManager.put("TabbedPane.selected", new Color(219, 234, 254));
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setBackground(NAVY_DARK);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void styleGoldButton(JButton btn) {
        btn.setBackground(new Color(37, 99, 235));
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setBackground(BG_WHITE);
        btn.setForeground(NAVY_DARK);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Border line = BorderFactory.createLineBorder(BORDER_GRAY, 1);
        Border pad  = BorderFactory.createEmptyBorder(7, 14, 7, 14);
        btn.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    public static void styleSuccessButton(JButton btn) {
        btn.setBackground(new Color(22, 163, 74));
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void styleDangerButton(JButton btn) {
        btn.setBackground(new Color(220, 38, 38));
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void styleCard(JPanel panel) {
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT_DARK);
        table.setBackground(BG_WHITE);
        table.setGridColor(BORDER_GRAY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY_DARK);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setBackground(NAVY_DARK);
            header.setForeground(Color.WHITE);
            header.setFont(FONT_BOLD);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
            header.setReorderingAllowed(false);
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? BG_WHITE : ROW_ALT);
                    c.setForeground(TEXT_DARK);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        });
    }
}
