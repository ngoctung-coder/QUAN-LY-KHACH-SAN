package hms.ui;

import hms.controller.AuthController;
import hms.model.ChucNang;
import hms.model.PhienDangNhap;
import hms.model.TaiKhoan;
import hms.model.VaiTro;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final AuthController authController = new AuthController();

    public MainFrame() {
        TaiKhoan tk = PhienDangNhap.getInstance().getTaiKhoanHienTai();
        String userText = tk != null ? tk.getTenDangNhap() + " | " + tk.getVaiTro().getTen() : "Chưa đăng nhập";
        setTitle("Hệ Thống Quản Lý Khách Sạn — " + userText);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeHMS.BG_LIGHT);

        // Thanh Header chuyên nghiệp
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeHMS.NAVY_DARK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ThemeHMS.GOLD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        JLabel lblBrand = new JLabel("HOTEL MANAGEMENT SYSTEM");
        lblBrand.setForeground(ThemeHMS.GOLD_LIGHT);
        lblBrand.setFont(ThemeHMS.FONT_TITLE);
        header.add(lblBrand, BorderLayout.WEST);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);
        JLabel lblUser = new JLabel("Phiên làm việc: " + userText);
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(ThemeHMS.FONT_REGULAR);
        JButton btnDangXuat = new JButton("Đăng xuất");
        ThemeHMS.styleGoldButton(btnDangXuat);
        btnDangXuat.addActionListener(e -> {
            authController.xuLyDangXuat();
            dispose();
            new LoginFrame().setVisible(true);
        });
        rightHeader.add(lblUser);
        rightHeader.add(btnDangXuat);
        header.add(rightHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        CardLayout cardLayout = new CardLayout();
        JPanel contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ThemeHMS.BG_LIGHT);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeHMS.NAVY_DARK);
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        sidebar.setPreferredSize(new Dimension(215, 0));

        JButton btnToggle = new JButton("☰  Thu gọn menu");
        btnToggle.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnToggle.setBackground(ThemeHMS.NAVY_MID);
        btnToggle.setForeground(Color.WHITE);
        btnToggle.setFont(ThemeHMS.FONT_BOLD);
        btnToggle.setFocusPainted(false);
        btnToggle.setOpaque(true);
        btnToggle.setBorderPainted(false);
        btnToggle.setHorizontalAlignment(SwingConstants.LEFT);
        btnToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnToggle.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btnToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sidebar.add(btnToggle);
        sidebar.add(Box.createVerticalStrut(10));

        java.util.List<JButton> menuButtons = new java.util.ArrayList<>();
        java.util.List<String> fullLabels = new java.util.ArrayList<>();
        java.util.List<String> shortLabels = new java.util.ArrayList<>();
        java.util.Set<String> loadedKeys = new java.util.HashSet<>();

        java.util.function.BiConsumer<String[], java.util.function.Supplier<JComponent>> addMenuItem = (meta, supplier) -> {
            String key = meta[0];
            String fullLabel = meta[1];
            String shortLabel = meta[2];

            JButton btn = new JButton(fullLabel);
            btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            btn.setBackground(ThemeHMS.NAVY_DARK);
            btn.setForeground(new Color(226, 232, 240));
            btn.setFont(ThemeHMS.FONT_BOLD);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            btn.setToolTipText(fullLabel);

            btn.addActionListener(e -> {
                if (!loadedKeys.contains(key)) {
                    contentPanel.add(supplier.get(), key);
                    loadedKeys.add(key);
                }
                cardLayout.show(contentPanel, key);
                for (JButton b : menuButtons) {
                    b.setBackground(ThemeHMS.NAVY_DARK);
                    b.setForeground(new Color(226, 232, 240));
                }
                btn.setBackground(new Color(37, 99, 235));
                btn.setForeground(Color.WHITE);
            });

            menuButtons.add(btn);
            fullLabels.add(fullLabel);
            shortLabels.add(shortLabel);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
        };

        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_PHONG)) {
            addMenuItem.accept(new String[]{"PHONG", "Sơ đồ phòng", "P"}, () -> new PhongPanel(tk != null ? tk.getVaiTro() : VaiTro.LE_TAN));
        }
        if (tk == null || tk.coQuyen(ChucNang.DAT_PHONG)) {
            addMenuItem.accept(new String[]{"DAT_PHONG", "Đặt phòng", "ĐP"}, DatPhongPanel::new);
        }
        if (tk == null || tk.coQuyen(ChucNang.CHECK_IN_OUT)) {
            addMenuItem.accept(new String[]{"LUU_TRU", "Lưu trú & Check-out", "LT"}, LuuTruPanel::new);
        }
        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_KHO)) {
            addMenuItem.accept(new String[]{"KHO", "Kho hàng", "KH"}, KhoHangPanel::new);
        }
        if (tk == null || tk.coQuyen(ChucNang.XEM_BAO_CAO)) {
            addMenuItem.accept(new String[]{"BAO_CAO", "Báo cáo doanh thu", "BC"}, BaoCaoPanel::new);
        }
        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_TAI_KHOAN) || tk.coQuyen(ChucNang.QUAN_LY_NHAN_SU)) {
            addMenuItem.accept(new String[]{"QUAN_TRI", "Quản trị & Nhân sự", "QT"}, QuanTriPanel::new);
        }

        if (!menuButtons.isEmpty()) {
            menuButtons.get(0).doClick();
        }

        final boolean[] collapsed = {false};
        btnToggle.addActionListener(e -> {
            collapsed[0] = !collapsed[0];
            if (collapsed[0]) {
                sidebar.setPreferredSize(new Dimension(58, 0));
                btnToggle.setText("☰");
                btnToggle.setHorizontalAlignment(SwingConstants.CENTER);
                for (int i = 0; i < menuButtons.size(); i++) {
                    menuButtons.get(i).setText(shortLabels.get(i));
                    menuButtons.get(i).setHorizontalAlignment(SwingConstants.CENTER);
                }
            } else {
                sidebar.setPreferredSize(new Dimension(215, 0));
                btnToggle.setText("☰  Thu gọn menu");
                btnToggle.setHorizontalAlignment(SwingConstants.LEFT);
                for (int i = 0; i < menuButtons.size(); i++) {
                    menuButtons.get(i).setText(fullLabels.get(i));
                    menuButtons.get(i).setHorizontalAlignment(SwingConstants.LEFT);
                }
            }
            sidebar.revalidate();
            sidebar.repaint();
        });

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }
}
