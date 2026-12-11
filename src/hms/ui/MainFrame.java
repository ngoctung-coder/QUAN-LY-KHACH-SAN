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

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(ThemeHMS.FONT_BOLD);
        tabs.setBackground(ThemeHMS.BG_LIGHT);
        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_PHONG)) {
            tabs.addTab("Sơ đồ phòng", new PhongPanel(tk != null ? tk.getVaiTro() : VaiTro.LE_TAN));
        }
        if (tk == null || tk.coQuyen(ChucNang.DAT_PHONG)) {
            tabs.addTab("Đặt phòng", new DatPhongPanel());
        }
        if (tk == null || tk.coQuyen(ChucNang.CHECK_IN_OUT)) {
            tabs.addTab("Lưu trú & Check-out", new LuuTruPanel());
        }
        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_KHO)) {
            tabs.addTab("Kho hàng", new KhoHangPanel());
        }
        if (tk == null || tk.coQuyen(ChucNang.XEM_BAO_CAO)) {
            tabs.addTab("Báo cáo doanh thu", new BaoCaoPanel());
        }
        if (tk == null || tk.coQuyen(ChucNang.QUAN_LY_TAI_KHOAN) || tk.coQuyen(ChucNang.QUAN_LY_NHAN_SU)) {
            tabs.addTab("Quản trị & Nhân sự", new QuanTriPanel());
        }
        add(tabs, BorderLayout.CENTER);
    }
}
