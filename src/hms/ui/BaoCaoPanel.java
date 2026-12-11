package hms.ui;

import hms.dao.DBConnection;
import hms.dao.KhoHangDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Màn hình Báo cáo & Thống kê Doanh thu (Nhóm 7: UC-41 đến UC-43).
 */
public class BaoCaoPanel extends JPanel {
    private final JLabel lblTongDoanhThu = new JLabel("0 đ", SwingConstants.CENTER);
    private final JLabel lblChiPhiKho = new JLabel("0 đ", SwingConstants.CENTER);
    private final JLabel lblLoiNhuan = new JLabel("0 đ", SwingConstants.CENTER);
    private final DefaultTableModel modelHD = new DefaultTableModel(
        new String[]{"Mã HĐ", "Mã lưu trú / Phiếu", "Ngày lập", "Tiền cọc", "Tổng thanh toán", "Đã thanh toán", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    public BaoCaoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.add(taoThe("TỔNG DOANH THU ĐÃ THU", lblTongDoanhThu, new Color(220, 252, 231)));
        cards.add(taoThe("CHI PHÍ NHẬP KHO", lblChiPhiKho, new Color(254, 226, 226)));
        cards.add(taoThe("LỢI NHUẬN RÒNG", lblLoiNhuan, new Color(219, 234, 254)));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(cards, BorderLayout.CENTER);
        JButton btnTaiLai = new JButton("Làm mới báo cáo");
        ThemeHMS.stylePrimaryButton(btnTaiLai);
        btnTaiLai.addActionListener(e -> taiBaoCao());
        top.add(btnTaiLai, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTable tbl = new JTable(modelHD);
        ThemeHMS.styleTable(tbl);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        taiBaoCao();
    }

    private JPanel taoThe(String tieuDe, JLabel giaTri, Color nen) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(nen);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lbl = new JLabel(tieuDe, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        giaTri.setFont(new Font("SansSerif", Font.BOLD, 20));
        p.add(lbl, BorderLayout.NORTH);
        p.add(giaTri, BorderLayout.CENTER);
        return p;
    }

    private void taiBaoCao() {
        modelHD.setRowCount(0);
        double tongThu = 0;
        String sql = "SELECT ma_hd, ma_luu_tru, ngay_lap, tien_da_coc, tong_thanh_toan, da_thanh_toan, trang_thai FROM hoa_don "
                + "UNION ALL "
                + "SELECT dc.ma_coc AS ma_hd, dc.ma_phieu AS ma_luu_tru, dc.thoi_gian AS ngay_lap, "
                + "dc.so_tien AS tien_da_coc, 0 AS tong_thanh_toan, 0 AS da_thanh_toan, 'MAT_COC_HUY_PHIEU' AS trang_thai "
                + "FROM dat_coc dc JOIN phieu_dat_phong p ON dc.ma_phieu = p.ma_phieu "
                + "WHERE p.trang_thai IN ('DA_HUY', 'KHONG_DEN') AND dc.so_tien > 0 "
                + "ORDER BY ngay_lap DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double tienCoc = rs.getDouble("tien_da_coc");
                double tongTT = rs.getDouble("tong_thanh_toan") + tienCoc;
                double daTra = rs.getDouble("da_thanh_toan") + tienCoc;
                tongThu += daTra;
                modelHD.addRow(new Object[]{
                    rs.getString("ma_hd"),
                    rs.getString("ma_luu_tru"),
                    rs.getTimestamp("ngay_lap"),
                    String.format("%,.0f đ", tienCoc),
                    String.format("%,.0f đ", tongTT),
                    String.format("%,.0f đ", daTra),
                    rs.getString("trang_thai")
                });
            }
            double chiPhiKho = new KhoHangDAO().tongChiPhiNhapKho();
            double loiNhuan = tongThu - chiPhiKho;
            lblTongDoanhThu.setText(String.format("%,.0f đ", tongThu));
            lblChiPhiKho.setText(String.format("%,.0f đ", chiPhiKho));
            lblLoiNhuan.setText(String.format("%,.0f đ", loiNhuan));
        } catch (Exception ex) {
            lblTongDoanhThu.setText("Chưa kết nối DB");
            lblChiPhiKho.setText("Chưa kết nối DB");
            lblLoiNhuan.setText("Chưa kết nối DB");
        }
    }
}
