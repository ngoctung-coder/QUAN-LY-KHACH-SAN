package hms.ui;

import hms.dao.DBConnection;
import hms.model.TaiKhoan;
import hms.model.VaiTro;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

/**
 * Màn hình Quản trị Hệ thống & Nhân sự.
 */
public class QuanTriPanel extends JPanel {
    private final DefaultTableModel modelTK = new DefaultTableModel(
        new String[]{"Tên đăng nhập", "Mã NV", "Họ tên", "Vai trò", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblTK = new JTable(modelTK);

    public QuanTriPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeHMS.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        ThemeHMS.styleCard(top);
        JButton btnTao = new JButton("Tạo tài khoản");
        JButton btnSuaNV = new JButton("Sửa tên / SĐT");
        JButton btnKhoaMo = new JButton("Khóa / Mở khóa");
        JButton btnDoiVaiTro = new JButton("Đổi vai trò");
        JButton btnResetMK = new JButton("Reset mật khẩu");
        JButton btnTaiLai = new JButton("Tải lại");

        ThemeHMS.styleSuccessButton(btnTao);
        ThemeHMS.stylePrimaryButton(btnSuaNV);
        ThemeHMS.styleDangerButton(btnKhoaMo);
        ThemeHMS.styleSecondaryButton(btnDoiVaiTro);
        ThemeHMS.styleSecondaryButton(btnResetMK);
        ThemeHMS.styleSecondaryButton(btnTaiLai);

        btnTao.addActionListener(e -> taoTaiKhoan());
        btnSuaNV.addActionListener(e -> suaThongTinNhanVien());
        btnKhoaMo.addActionListener(e -> khoaHoacMoKhoa());
        btnDoiVaiTro.addActionListener(e -> doiVaiTro());
        btnResetMK.addActionListener(e -> resetMatKhau());
        btnTaiLai.addActionListener(e -> taiTaiKhoan());

        top.add(btnTao);
        top.add(btnSuaNV);
        top.add(btnKhoaMo);
        top.add(btnDoiVaiTro);
        top.add(btnResetMK);
        top.add(btnTaiLai);
        add(top, BorderLayout.NORTH);

        ThemeHMS.styleTable(tblTK);
        tblTK.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblTK), BorderLayout.CENTER);

        taiTaiKhoan();
    }

    private void taiTaiKhoan() {
        modelTK.setRowCount(0);
        String sql = "SELECT tk.ten_dang_nhap, tk.ma_nv, nv.ho_ten, tk.vai_tro, tk.bi_khoa " +
                     "FROM tai_khoan tk JOIN nhan_vien nv ON tk.ma_nv = nv.ma_nv ORDER BY tk.ma_nv";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelTK.addRow(new Object[]{
                    rs.getString("ten_dang_nhap"),
                    rs.getString("ma_nv"),
                    rs.getString("ho_ten"),
                    rs.getString("vai_tro"),
                    rs.getBoolean("bi_khoa") ? "ĐANG KHÓA" : "Hoạt động"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tải được tài khoản từ CSDL: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taoTaiKhoan() {
        JTextField txtMaNV = new JTextField();
        JTextField txtHoTen = new JTextField();
        JTextField txtSDT = new JTextField("0901000099");
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField("123456");
        JComboBox<VaiTro> cbVaiTro = new JComboBox<>(VaiTro.values());

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Mã nhân viên (VD: NV05):")); p.add(txtMaNV);
        p.add(new JLabel("Họ tên nhân viên:")); p.add(txtHoTen);
        p.add(new JLabel("Số điện thoại:")); p.add(txtSDT);
        p.add(new JLabel("Tên đăng nhập:")); p.add(txtUser);
        p.add(new JLabel("Mật khẩu:")); p.add(txtPass);
        p.add(new JLabel("Vai trò:")); p.add(cbVaiTro);

        if (JOptionPane.showConfirmDialog(this, p, "Tạo nhân viên & tài khoản (UC-45/46)", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String maNV = txtMaNV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        VaiTro vt = (VaiTro) cbVaiTro.getSelectedItem();
        if (maNV.isEmpty() || hoTen.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String sqlNV = "INSERT INTO nhan_vien (ma_nv, ho_ten, so_dien_thoai, bo_phan, vai_tro, ngay_vao_lam, dang_lam_viec) VALUES (?, ?, ?, ?, ?, ?, TRUE)";
        String sqlTK = "INSERT INTO tai_khoan (ten_dang_nhap, ma_nv, mat_khau_bam, vai_tro, bi_khoa, so_lan_sai_lien_tiep) VALUES (?, ?, ?, ?, FALSE, 0)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlNV)) {
                    ps.setString(1, maNV);
                    ps.setString(2, hoTen);
                    ps.setString(3, txtSDT.getText().trim());
                    ps.setString(4, vt.getTen());
                    ps.setString(5, vt.name());
                    ps.setDate(6, Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps2 = c.prepareStatement(sqlTK)) {
                    ps2.setString(1, user);
                    ps2.setString(2, maNV);
                    ps2.setString(3, TaiKhoan.bamMatKhau(pass));
                    ps2.setString(4, vt.name());
                    ps2.executeUpdate();
                }
                c.commit();
                JOptionPane.showMessageDialog(this, "Đã tạo tài khoản " + user + " thành công!");
                taiTaiKhoan();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tạo tài khoản: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void khoaHoacMoKhoa() {
        int row = tblTK.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        String user = String.valueOf(modelTK.getValueAt(row, 0));
        boolean dangKhoa = "ĐANG KHÓA".equals(String.valueOf(modelTK.getValueAt(row, 4)));
        String sql = "UPDATE tai_khoan SET bi_khoa = ?, so_lan_sai_lien_tiep = 0 WHERE ten_dang_nhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, !dangKhoa);
            ps.setString(2, user);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, (dangKhoa ? "Đã mở khóa" : "Đã khóa") + " tài khoản: " + user);
            taiTaiKhoan();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doiVaiTro() {
        int row = tblTK.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        String user = String.valueOf(modelTK.getValueAt(row, 0));
        VaiTro moi = (VaiTro) JOptionPane.showInputDialog(this, "Chọn vai trò mới cho " + user + ":",
            "Đổi vai trò (UC-45)", JOptionPane.PLAIN_MESSAGE, null, VaiTro.values(), VaiTro.LE_TAN);
        if (moi == null) return;
        String sql = "UPDATE tai_khoan SET vai_tro = ? WHERE ten_dang_nhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, moi.name());
            ps.setString(2, user);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Đã đổi vai trò " + user + " thành " + moi.getTen());
            taiTaiKhoan();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi đổi vai trò: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetMatKhau() {
        int row = tblTK.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        String user = String.valueOf(modelTK.getValueAt(row, 0));
        String mkMoi = JOptionPane.showInputDialog(this, "Nhập mật khẩu mới cho " + user + ":", "123456");
        if (mkMoi == null || mkMoi.trim().isEmpty()) return;
        String sql = "UPDATE tai_khoan SET mat_khau_bam = ?, bi_khoa = FALSE, so_lan_sai_lien_tiep = 0 WHERE ten_dang_nhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, TaiKhoan.bamMatKhau(mkMoi.trim()));
            ps.setString(2, user);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Đã đặt lại mật khẩu cho " + user);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi reset mật khẩu: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaThongTinNhanVien() {
        int row = tblTK.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản để sửa.");
            return;
        }
        String maNV = String.valueOf(modelTK.getValueAt(row, 1));
        String hoTenCu = String.valueOf(modelTK.getValueAt(row, 2));
        JTextField txtHoTen = new JTextField(hoTenCu);
        JTextField txtSDT = new JTextField();

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Mã nhân viên:")); p.add(new JLabel(maNV));
        p.add(new JLabel("Họ tên mới:")); p.add(txtHoTen);
        p.add(new JLabel("Số điện thoại mới (bỏ trống nếu giữ nguyên):")); p.add(txtSDT);

        if (JOptionPane.showConfirmDialog(this, p, "Sửa thông tin nhân viên", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String hoTenMoi = txtHoTen.getText().trim();
        String sdtMoi = txtSDT.getText().trim();
        if (hoTenMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên không được để trống.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try (Connection c = DBConnection.getConnection()) {
            String sql = sdtMoi.isEmpty()
                    ? "UPDATE nhan_vien SET ho_ten = ? WHERE ma_nv = ?"
                    : "UPDATE nhan_vien SET ho_ten = ?, so_dien_thoai = ? WHERE ma_nv = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, hoTenMoi);
                if (sdtMoi.isEmpty()) {
                    ps.setString(2, maNV);
                } else {
                    ps.setString(2, sdtMoi);
                    ps.setString(3, maNV);
                }
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Đã cập nhật thông tin nhân viên " + maNV + "!");
            taiTaiKhoan();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật CSDL: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }
}
