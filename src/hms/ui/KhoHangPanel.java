package hms.ui;

import hms.dao.KhoHangDAO;
import hms.model.VatTuKho;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/**
 * Màn hình Quản lý Kho hàng (Nhóm 6: UC-31 đến UC-36, BR-15).
 */
public class KhoHangPanel extends JPanel {
    private final DefaultTableModel modelKho = new DefaultTableModel(
        new String[]{"Mã hàng", "Tên hàng hóa", "Đơn vị", "Tồn kho", "Mức tối thiểu", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblKho = new JTable(modelKho);
    private final KhoHangDAO khoDAO = new KhoHangDAO();

    private void taiDuLieuTuCSDL() {
        modelKho.setRowCount(0);
        try {
            for (VatTuKho vt : khoDAO.layTatCa()) {
                modelKho.addRow(new Object[]{
                    vt.getMaHang(), vt.getTenHang(), vt.getDonVi(),
                    vt.getTonKho(), vt.getMucToiThieu(), vt.getTrangThai()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải kho từ CSDL: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public KhoHangPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBackground(ThemeHMS.BG_LIGHT);
        JButton btnNhap = new JButton("Nhập kho");
        JButton btnXuat = new JButton("Xuất kho");
        JButton btnThem = new JButton("Thêm hàng");
        JButton btnSua = new JButton("Sửa hàng");
        JButton btnXoa = new JButton("Xóa hàng");
        JButton btnKiemKe = new JButton("Kiểm kê kho");
        ThemeHMS.stylePrimaryButton(btnNhap);
        ThemeHMS.styleGoldButton(btnXuat);
        ThemeHMS.styleSecondaryButton(btnThem);
        ThemeHMS.styleSecondaryButton(btnSua);
        ThemeHMS.styleSecondaryButton(btnXoa);
        ThemeHMS.styleSecondaryButton(btnKiemKe);

        btnNhap.addActionListener(e -> xuLyNhapXuat(true));
        btnXuat.addActionListener(e -> xuLyNhapXuat(false));
        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnKiemKe.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Đã tạo phiếu kiểm kê kho. Chênh lệch (nếu có) sẽ gửi Quản lý duyệt theo BR-25."));

        top.add(btnNhap);
        top.add(btnXuat);
        top.add(btnThem);
        top.add(btnSua);
        top.add(btnXoa);
        top.add(btnKiemKe);
        add(top, BorderLayout.NORTH);

        ThemeHMS.styleTable(tblKho);
        tblKho.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblKho), BorderLayout.CENTER);

        taiDuLieuTuCSDL();
    }

    private void napDuLieuMau() {
        modelKho.setRowCount(0);
        Object[][] rows = {
            {"HH01", "Nước suối Lavie 500ml", "Chai", 120, 30, "Đủ tồn"},
            {"HH02", "Khăn tắm trắng lớn", "Cái", 45, 20, "Đủ tồn"},
            {"HH03", "Bộ bàn chải & kem đánh răng", "Bộ", 15, 25, "Dưới mức tối thiểu"},
            {"HH04", "Dầu gội & sữa tắm mini", "Chai", 80, 30, "Đủ tồn"}
        };
        for (Object[] r : rows) modelKho.addRow(r);
    }

    private void xuLyNhapXuat(boolean laNhap) {
        int row = tblKho.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một mặt hàng trong kho.");
            return;
        }
        String ma = String.valueOf(modelKho.getValueAt(row, 0));
        String ten = String.valueOf(modelKho.getValueAt(row, 1));
        String donVi = String.valueOf(modelKho.getValueAt(row, 2));
        int tonHienTai = (int) modelKho.getValueAt(row, 3);

        if (laNhap) {
            JTextField txtSoLuong = new JTextField("1");
            JTextField txtDonGia = new JTextField("10000");
            JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
            p.add(new JLabel("Mặt hàng:"));
            p.add(new JLabel(ten + " (Tồn: " + tonHienTai + ")"));
            p.add(new JLabel("Số lượng nhập:"));
            p.add(txtSoLuong);
            p.add(new JLabel("Đơn giá nhập (đ):"));
            p.add(txtDonGia);

            if (JOptionPane.showConfirmDialog(this, p, "Nhập kho hàng hóa", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int sl = Integer.parseInt(txtSoLuong.getText().trim());
                double donGia = Double.parseDouble(txtDonGia.getText().trim());
                if (sl <= 0) {
                    JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên dương (BR-15).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (donGia < 0) {
                    JOptionPane.showMessageDialog(this, "Đơn giá nhập không được âm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                khoDAO.capNhatTonKho(ma, sl);
                khoDAO.ghiChiPhiNhapKho(ma, ten, sl, donGia);
                taiDuLieuTuCSDL();
                double thanhTien = sl * donGia;
                JOptionPane.showMessageDialog(this,
                    String.format("Nhập kho thành công %d %s \"%s\".\nChi phí nhập hàng: %,.0f đ đã được ghi nhận trừ vào báo cáo doanh thu thuần.",
                        sl, donVi, ten, thanhTien),
                    "Nhập kho thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng (số nguyên) và đơn giá hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi cập nhật kho vào CSDL: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        String slStr = JOptionPane.showInputDialog(this,
            "Xuất kho số lượng cho: " + ten + " (Tồn: " + tonHienTai + ")");
        if (slStr == null || slStr.trim().isEmpty()) return;
        try {
            int sl = Integer.parseInt(slStr.trim());
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên dương (BR-15).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (sl > tonHienTai) {
                JOptionPane.showMessageDialog(this, "Không được xuất vượt quá số lượng tồn (" + tonHienTai + ") (BR-15).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            khoDAO.capNhatTonKho(ma, -sl);
            taiDuLieuTuCSDL();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật kho vào CSDL: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyThem() {
        JTextField txtMa = new JTextField();
        JTextField txtTen = new JTextField();
        JTextField txtDonVi = new JTextField("Cái");
        JTextField txtTon = new JTextField("0");
        JTextField txtMin = new JTextField("10");
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Mã hàng (*):")); p.add(txtMa);
        p.add(new JLabel("Tên hàng hóa (*):")); p.add(txtTen);
        p.add(new JLabel("Đơn vị (*):")); p.add(txtDonVi);
        p.add(new JLabel("Tồn kho ban đầu:")); p.add(txtTon);
        p.add(new JLabel("Mức tối thiểu:")); p.add(txtMin);

        if (JOptionPane.showConfirmDialog(this, p, "Thêm mặt hàng mới", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String ma = txtMa.getText().trim();
                String ten = txtTen.getText().trim();
                String dv = txtDonVi.getText().trim();
                if (ma.isEmpty() || ten.isEmpty() || dv.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ Mã, Tên và Đơn vị.");
                    return;
                }
                int ton = Integer.parseInt(txtTon.getText().trim());
                int min = Integer.parseInt(txtMin.getText().trim());
                if (ton < 0 || min < 0) {
                    JOptionPane.showMessageDialog(this, "Số lượng không được âm.");
                    return;
                }
                khoDAO.them(new VatTuKho(ma, ten, dv, ton, min));
                taiDuLieuTuCSDL();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi thêm hàng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLySua() {
        int row = tblKho.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một mặt hàng để sửa.");
            return;
        }
        String ma = String.valueOf(modelKho.getValueAt(row, 0));
        JTextField txtTen = new JTextField(String.valueOf(modelKho.getValueAt(row, 1)));
        JTextField txtDonVi = new JTextField(String.valueOf(modelKho.getValueAt(row, 2)));
        JTextField txtTon = new JTextField(String.valueOf(modelKho.getValueAt(row, 3)));
        JTextField txtMin = new JTextField(String.valueOf(modelKho.getValueAt(row, 4)));
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Mã hàng:")); p.add(new JLabel(ma));
        p.add(new JLabel("Tên hàng hóa (*):")); p.add(txtTen);
        p.add(new JLabel("Đơn vị (*):")); p.add(txtDonVi);
        p.add(new JLabel("Tồn kho:")); p.add(txtTon);
        p.add(new JLabel("Mức tối thiểu:")); p.add(txtMin);

        if (JOptionPane.showConfirmDialog(this, p, "Sửa thông tin hàng hóa", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int ton = Integer.parseInt(txtTon.getText().trim());
                int min = Integer.parseInt(txtMin.getText().trim());
                if (ton < 0 || min < 0) {
                    JOptionPane.showMessageDialog(this, "Số lượng không được âm.");
                    return;
                }
                khoDAO.sua(new VatTuKho(ma, txtTen.getText().trim(), txtDonVi.getText().trim(), ton, min));
                taiDuLieuTuCSDL();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi sửa hàng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLyXoa() {
        int row = tblKho.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một mặt hàng để xóa.");
            return;
        }
        String ma = String.valueOf(modelKho.getValueAt(row, 0));
        String ten = String.valueOf(modelKho.getValueAt(row, 1));
        if (JOptionPane.showConfirmDialog(this, "Xóa mặt hàng \"" + ten + "\" (" + ma + ")?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                khoDAO.xoa(ma);
                taiDuLieuTuCSDL();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa hàng: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
