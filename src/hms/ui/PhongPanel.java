package hms.ui;

import hms.model.Phong;
import hms.model.TrangThaiPhong;
import hms.model.VaiTro;
import hms.service.NghiepVuException;
import hms.service.PhongEventBus;
import hms.service.PhongObserver;
import hms.service.PhongService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Màn hình danh sách và trạng thái phòng (UC-03, UC-02). */
public class PhongPanel extends JPanel implements PhongObserver {

    private static final TrangThaiPhong[] TRANG_THAI = TrangThaiPhong.values();

    private final VaiTro vaiTro;
    private final PhongService service = new PhongService();
    private final hms.dao.PhieuDatPhongDAO phieuDAO = new hms.dao.PhieuDatPhongDAO();
    private final JComboBox<String> cbLoc = new JComboBox<>();
    private final JTextField txtNgayXem = new JTextField(java.time.LocalDate.now().toString(), 10);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Số phòng", "Tầng", "Loại", "Trạng thái (theo ngày)", "Lịch đặt ngày đang xem", "Ngừng sử dụng"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable bang = new JTable(model);
    private List<Phong> dsHienThi = new ArrayList<>();
    private List<TrangThaiPhong> dsTrangThaiHienThi = new ArrayList<>();

    public PhongPanel(VaiTro vaiTro) {
        this.vaiTro = vaiTro;
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeHMS.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        cbLoc.setFont(ThemeHMS.FONT_REGULAR);
        cbLoc.addItem("Tất cả");
        for (TrangThaiPhong t : TRANG_THAI) cbLoc.addItem(t.getTen());

        JButton btnLocNgay = new JButton("Lọc theo ngày");
        ThemeHMS.styleGoldButton(btnLocNgay);
        JButton btnDoi = new JButton("Sửa trạng thái");
        ThemeHMS.stylePrimaryButton(btnDoi);
        JButton btnLamMoi = new JButton("Làm mới");
        ThemeHMS.styleSecondaryButton(btnLamMoi);

        JPanel thanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        thanh.setBackground(ThemeHMS.BG_LIGHT);
        JLabel lblNgay = new JLabel("Ngày xem (yyyy-MM-dd):");
        lblNgay.setFont(ThemeHMS.FONT_BOLD);
        lblNgay.setForeground(ThemeHMS.TEXT_DARK);
        JLabel lblLoc = new JLabel("Trạng thái:");
        lblLoc.setFont(ThemeHMS.FONT_BOLD);
        lblLoc.setForeground(ThemeHMS.TEXT_DARK);
        thanh.add(lblNgay);
        thanh.add(txtNgayXem);
        thanh.add(btnLocNgay);
        thanh.add(btnDoi);
        thanh.add(lblLoc);
        thanh.add(cbLoc);
        thanh.add(btnLamMoi);
        add(thanh, BorderLayout.NORTH);

        ThemeHMS.styleTable(bang);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setDefaultRenderer(Object.class, new BangRenderer());
        add(new JScrollPane(bang), BorderLayout.CENTER);

        cbLoc.addActionListener(e -> taiDuLieu());
        btnLocNgay.addActionListener(e -> taiDuLieu());
        btnLamMoi.addActionListener(e -> taiDuLieu());
        btnDoi.addActionListener(e -> doiTrangThai());

        PhongEventBus.getInstance().dangKy(this);
        taiDuLieu();
    }

    @Override
    public void onPhongTrangThaiChanged(String soPhong) {
        SwingUtilities.invokeLater(this::taiDuLieu);
    }

    private void taiDuLieu() {
        java.time.LocalDate ngayXem;
        try {
            ngayXem = java.time.LocalDate.parse(txtNgayXem.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ngày xem không hợp lệ (định dạng yyyy-MM-dd).", "Lỗi ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int i = cbLoc.getSelectedIndex();
        TrangThaiPhong loc = i <= 0 ? null : TRANG_THAI[i - 1];
        List<Phong> tatCa;
        java.util.Map<String, String> lichTheoNgay;
        try {
            tatCa = service.danhSach(null);
            lichTheoNgay = phieuDAO.layLichDatTheoNgay(ngayXem);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dsHienThi = new ArrayList<>();
        dsTrangThaiHienThi = new ArrayList<>();
        model.setRowCount(0);
        boolean laTuongLai = ngayXem.isAfter(java.time.LocalDate.now());
        for (Phong p : tatCa) {
            String lich = lichTheoNgay.get(p.getSoPhong());
            TrangThaiPhong ttHieuLuc;
            String moTaLich = "Trống ngày " + ngayXem;
            if (p.isNgungSuDung() || p.getTrangThai() == TrangThaiPhong.BAO_TRI) {
                ttHieuLuc = p.getTrangThai();
                moTaLich = "Bảo trì / Ngừng sử dụng";
            } else if (!laTuongLai && p.getTrangThai() == TrangThaiPhong.DANG_DON_DEP) {
                ttHieuLuc = TrangThaiPhong.DANG_DON_DEP;
                moTaLich = (lich != null) ? "Đang dọn dẹp (cần chuyển Trống trước khi Check-in)" : "Đang dọn dẹp";
            } else if (lich != null) {
                String[] parts = lich.split("\\|");
                String ttPhieu = parts[0];
                String khoang = parts.length > 1 ? parts[1] : "";
                if ("DA_NHAN_PHONG".equals(ttPhieu)) {
                    ttHieuLuc = TrangThaiPhong.DANG_SU_DUNG;
                    moTaLich = "Đang ở (" + khoang + ")";
                } else {
                    ttHieuLuc = TrangThaiPhong.DA_DAT;
                    moTaLich = "Đã đặt (" + khoang + ")";
                }
            } else if (!laTuongLai && p.getTrangThai() == TrangThaiPhong.DANG_SU_DUNG) {
                ttHieuLuc = p.getTrangThai();
                moTaLich = p.getTrangThai().getTen();
            } else {
                ttHieuLuc = TrangThaiPhong.TRONG;
            }
            if (loc != null && ttHieuLuc != loc) continue;
            dsHienThi.add(p);
            dsTrangThaiHienThi.add(ttHieuLuc);
            model.addRow(new Object[]{
                    p.getSoPhong(),
                    String.valueOf(p.getTang()),
                    p.getMaLoai(),
                    ttHieuLuc.getTen(),
                    moTaLich,
                    p.isNgungSuDung() ? "Có" : "Không"
            });
        }
    }

    private void doiTrangThai() {
        int row = bang.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một phòng trước.");
            return;
        }
        Phong p = dsHienThi.get(row);
        List<TrangThaiPhong> ds = service.chuyenHopLe(p.getTrangThai(), vaiTro);
        if (ds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Không có thao tác đổi trạng thái nào cho vai trò này từ trạng thái hiện tại.");
            return;
        }

        String[] nhan = ds.stream().map(TrangThaiPhong::getTen).toArray(String[]::new);
        String chon = (String) JOptionPane.showInputDialog(this,
                "Chuyển phòng " + p.getSoPhong() + " sang:", "Đổi trạng thái",
                JOptionPane.PLAIN_MESSAGE, null, nhan, nhan[0]);
        if (chon == null) return;
        TrangThaiPhong moi = ds.get(Arrays.asList(nhan).indexOf(chon));

        String ghiChu = null;
        if (moi == TrangThaiPhong.BAO_TRI) {
            ghiChu = JOptionPane.showInputDialog(this, "Ghi chú (bắt buộc khi đưa vào bảo trì):");
            if (ghiChu == null) return;
        }

        try {
            service.doiTrangThai(p.getSoPhong(), moi, ghiChu, vaiTro);
            taiDuLieu();
        } catch (NghiepVuException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Không thể đổi trạng thái",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Tô màu dòng theo trạng thái; phòng ngừng sử dụng có màu xám riêng. */
    private class BangRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (!sel && row < dsHienThi.size()) {
                TrangThaiPhong tt = row < dsTrangThaiHienThi.size() ? dsTrangThaiHienThi.get(row) : dsHienThi.get(row).getTrangThai();
                setBackground(mauNen(dsHienThi.get(row), tt));
                setForeground(ThemeHMS.TEXT_DARK);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private static Color mauNen(Phong p, TrangThaiPhong tt) {
        if (p.isNgungSuDung()) return new Color(0xBDBDBD);
        switch (tt) {
            case TRONG:        return new Color(0xC8E6C9);
            case DA_DAT:       return new Color(0xBBDEFB);
            case DANG_SU_DUNG: return new Color(0xFFE0B2);
            case DANG_DON_DEP: return new Color(0xFFF9C4);
            case BAO_TRI:      return new Color(0xFFCDD2);
            default:           return Color.WHITE;
        }
    }
}
