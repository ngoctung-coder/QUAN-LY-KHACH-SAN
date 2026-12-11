package hms.ui;

import hms.controller.AuthController;
import hms.model.VaiTro;
import hms.service.NghiepVuException;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthController authController = new AuthController();
    private final JTextField txtUser = new JTextField("letan", 18);
    private final JPasswordField txtPass = new JPasswordField("123456", 18);

    public LoginFrame() {
        setTitle("Đăng nhập Hệ thống Quản lý Khách sạn (UC-44)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(ThemeHMS.BG_LIGHT);

        JLabel lblTitle = new JLabel("QUẢN LÝ KHÁCH SẠN — ĐĂNG NHẬP", SwingConstants.CENTER);
        lblTitle.setFont(ThemeHMS.FONT_TITLE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(ThemeHMS.NAVY_DARK);
        lblTitle.setForeground(ThemeHMS.GOLD_LIGHT);
        lblTitle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, ThemeHMS.GOLD),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)
        ));
        add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(ThemeHMS.BG_LIGHT);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setFont(ThemeHMS.FONT_REGULAR);
        lblUser.setForeground(ThemeHMS.TEXT_DARK);
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(ThemeHMS.FONT_REGULAR);
        lblPass.setForeground(ThemeHMS.TEXT_DARK);
        txtUser.setFont(ThemeHMS.FONT_REGULAR);
        txtPass.setFont(ThemeHMS.FONT_REGULAR);

        g.gridx = 0; g.gridy = 0; form.add(lblUser, g);
        g.gridx = 1; form.add(txtUser, g);
        g.gridx = 0; g.gridy = 1; form.add(lblPass, g);
        g.gridx = 1; form.add(txtPass, g);

        JButton btnLogin = new JButton("Đăng nhập");
        ThemeHMS.stylePrimaryButton(btnLogin);
        btnLogin.addActionListener(e -> thucHienDangNhap());
        g.gridx = 1; g.gridy = 2; form.add(btnLogin, g);
        add(form, BorderLayout.CENTER);

        JPanel devPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        devPanel.setBackground(ThemeHMS.BG_LIGHT);
        devPanel.setBorder(BorderFactory.createTitledBorder("Đăng nhập nhanh (Dev Demo)"));
        for (VaiTro vt : VaiTro.values()) {
            JButton b = new JButton(vt.name());
            ThemeHMS.styleSecondaryButton(b);
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ThemeHMS.BORDER_GRAY, 1),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
            b.addActionListener(e -> {
                authController.xuLyDangNhapNhanhDev(vt);
                moMainFrame();
            });
            devPanel.add(b);
        }
        add(devPanel, BorderLayout.SOUTH);
    }

    private void thucHienDangNhap() {
        try {
            authController.xuLyDangNhap(txtUser.getText(), new String(txtPass.getPassword()));
            moMainFrame();
        } catch (NghiepVuException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moMainFrame() {
        dispose();
        new MainFrame().setVisible(true);
    }
}
