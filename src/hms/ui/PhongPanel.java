package hms.ui;

import hms.dao.KhoHangDAO;
import hms.model.ChiTietDatPhong;
import hms.model.PhieuDatPhong;
import hms.model.Phong;
import hms.model.TrangThaiDatPhong;
import hms.model.TrangThaiPhong;
import hms.model.VaiTro;
import hms.model.VatTuKho;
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
        JButton btnThietBi = new JButton("Thiết bị trong phòng");
        ThemeHMS.stylePrimaryButton(btnThietBi);
        JButton btnBaoVatTu = new JButton("Báo vật tư 1 phòng");
        ThemeHMS.styleSuccessButton(btnBaoVatTu);
        JButton btnBaoTatCa = new JButton("Báo tổng vật tư đã dùng (Tất cả phòng)");
        ThemeHMS.styleGoldButton(btnBaoTatCa);
        JButton btnLamMoi = new JButton("Làm mới");
        ThemeHMS.styleSecondaryButton(btnLamMoi);

        JPanel thanhLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        thanhLoc.setBackground(ThemeHMS.BG_LIGHT);
        JLabel lblNgay = new JLabel("Ngày xem (yyyy-MM-dd):");
        lblNgay.setFont(ThemeHMS.FONT_BOLD);
        lblNgay.setForeground(ThemeHMS.TEXT_DARK);
        JLabel lblLoc = new JLabel("Trạng thái:");
        lblLoc.setFont(ThemeHMS.FONT_BOLD);
        lblLoc.setForeground(ThemeHMS.TEXT_DARK);
        thanhLoc.add(lblNgay);
        thanhLoc.add(txtNgayXem);
        thanhLoc.add(btnLocNgay);
        thanhLoc.add(lblLoc);
        thanhLoc.add(cbLoc);
        thanhLoc.add(btnLamMoi);

        JPanel thanhTacVu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        thanhTacVu.setBackground(ThemeHMS.BG_LIGHT);
        thanhTacVu.add(btnDoi);
        thanhTacVu.add(btnThietBi);
        thanhTacVu.add(btnBaoVatTu);
        thanhTacVu.add(btnBaoTatCa);

        JPanel thanh = new JPanel(new GridLayout(2, 1, 0, 2));
        thanh.setBackground(ThemeHMS.BG_LIGHT);
        thanh.add(thanhLoc);
        thanh.add(thanhTacVu);
        add(thanh, BorderLayout.NORTH);

        ThemeHMS.styleTable(bang);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setDefaultRenderer(Object.class, new BangRenderer());
        add(new JScrollPane(bang), BorderLayout.CENTER);

        cbLoc.addActionListener(e -> taiDuLieu());
        btnLocNgay.addActionListener(e -> taiDuLieu());
        btnLamMoi.addActionListener(e -> taiDuLieu());
        btnDoi.addActionListener(e -> doiTrangThai());
        btnThietBi.addActionListener(e -> moDialogQuanLyThietBiPhong());
        btnBaoVatTu.addActionListener(e -> baoVatTuPhong());
        btnBaoTatCa.addActionListener(e -> baoVatTuTatCaPhong());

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
                    hms.model.LoaiPhong.tenTiengViet(p.getMaLoai()),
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

    private void baoVatTuPhong() {
        int row = bang.getSelectedRow();
        if (row < 0 || row >= dsHienThi.size()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một phòng trước.");
            return;
        }
        String soPhong = dsHienThi.get(row).getSoPhong();
        int soNguoi = timSoNguoiTrongPhong(soPhong);

        KhoHangDAO khoDAO = new KhoHangDAO();
        java.util.Map<String, VatTuKho> vatTuMap = new java.util.HashMap<>();
        try {
            for (VatTuKho vt : khoDAO.layTatCa()) {
                vatTuMap.put(vt.getMaHang(), vt);
            }
        } catch (Exception ignored) {
        }

        String[] maHangs = {"HH01", "HH03", "HH05", "HH04"};
        String[] tenMacDinh = {
            "Nước suối Lavie 500ml",
            "Bộ bàn chải & kem đánh răng",
            "Dao cạo râu",
            "Dầu gội & sữa tắm mini"
        };
        int[] dinhMuc = {2, soNguoi, 1, 1};

        JTextField[] fields = new JTextField[maHangs.length];
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Phòng / Số khách:"));
        p.add(new JLabel("Phòng " + soPhong + " (" + soNguoi + " người)"));

        String[] tenThucTe = new String[maHangs.length];
        for (int i = 0; i < maHangs.length; i++) {
            VatTuKho vt = vatTuMap.get(maHangs[i]);
            tenThucTe[i] = (vt != null && vt.getTenHang() != null) ? vt.getTenHang() : tenMacDinh[i];
            String tonInfo = vt != null ? " [Tồn: " + vt.getTonKho() + "]" : "";
            p.add(new JLabel(tenThucTe[i] + " (" + maHangs[i] + ")" + tonInfo + ":"));
            fields[i] = new JTextField(String.valueOf(dinhMuc[i]));
            p.add(fields[i]);
        }

        if (JOptionPane.showConfirmDialog(this, p,
                "Báo vật tư phòng " + soPhong + " (Buồng phòng)",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        int[] soLuongs = new int[maHangs.length];
        boolean coVatTu = false;
        for (int i = 0; i < maHangs.length; i++) {
            String raw = fields[i].getText().trim();
            if (raw.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng của " + tenThucTe[i] + " không được để trống (nhập 0 nếu không dùng).",
                        "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                soLuongs[i] = Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng của " + tenThucTe[i] + " phải là số nguyên.",
                        "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (soLuongs[i] < 0) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng của " + tenThucTe[i] + " không được âm.",
                        "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (soLuongs[i] > 0) {
                coVatTu = true;
                VatTuKho vt = vatTuMap.get(maHangs[i]);
                if (vt != null && soLuongs[i] > vt.getTonKho()) {
                    JOptionPane.showMessageDialog(this,
                            "Mặt hàng " + tenThucTe[i] + " chỉ còn tồn " + vt.getTonKho() + ", không đủ xuất " + soLuongs[i] + ".",
                            "Không đủ tồn kho", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        if (!coVatTu) {
            JOptionPane.showMessageDialog(this, "Không có vật tư nào có số lượng > 0 để báo cáo xuống kho.");
            return;
        }

        try {
            StringBuilder tomTat = new StringBuilder("Đã báo vật tư phòng " + soPhong + " xuống kho:\n");
            for (int i = 0; i < maHangs.length; i++) {
                if (soLuongs[i] > 0) {
                    khoDAO.xuatVatTuSuDung("", soPhong, maHangs[i], tenThucTe[i], soLuongs[i], 0.0, "BUONG_PHONG");
                    tomTat.append("- ").append(tenThucTe[i]).append(" (").append(maHangs[i]).append("): ").append(soLuongs[i]).append("\n");
                }
            }
            JOptionPane.showMessageDialog(this, tomTat.toString(), "Báo vật tư phòng thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi báo vật tư xuống kho: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void baoVatTuTatCaPhong() {
        List<Phong> tatCaPhong;
        try {
            tatCaPhong = service.danhSach(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        KhoHangDAO khoDAO = new KhoHangDAO();
        java.util.Map<String, VatTuKho> vatTuMap = new java.util.HashMap<>();
        try {
            for (VatTuKho vt : khoDAO.layTatCa()) {
                vatTuMap.put(vt.getMaHang(), vt);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải tồn kho vật tư: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int soPhongDangDung = 0;
        int tongNguoiGoiY = 0;
        for (Phong ph : tatCaPhong) {
            if (!ph.isNgungSuDung() && (ph.getTrangThai() == TrangThaiPhong.DANG_SU_DUNG
                    || ph.getTrangThai() == TrangThaiPhong.DANG_DON_DEP)) {
                soPhongDangDung++;
                tongNguoiGoiY += timSoNguoiTrongPhong(ph.getSoPhong());
            }
        }

        String[] maHangs = {"HH01", "HH03", "HH05", "HH04"};
        String[] tenMacDinh = {"Nước suối Lavie 500ml", "Bộ bàn chải & kem đánh răng", "Dao cạo râu", "Dầu gội & sữa tắm mini"};
        int[] goiYTong = {soPhongDangDung * 2, tongNguoiGoiY, soPhongDangDung, soPhongDangDung};

        String[] tenThucTe = new String[maHangs.length];
        JTextField[] fields = new JTextField[maHangs.length];
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Phạm vi báo cáo:"));
        p.add(new JLabel("Tổng tất cả các phòng (" + soPhongDangDung + " phòng đang ở/dọn)"));

        for (int i = 0; i < maHangs.length; i++) {
            VatTuKho vt = vatTuMap.get(maHangs[i]);
            tenThucTe[i] = (vt != null && vt.getTenHang() != null) ? vt.getTenHang() : tenMacDinh[i];
            String tonInfo = vt != null ? " [Tồn: " + vt.getTonKho() + "]" : "";
            p.add(new JLabel(tenThucTe[i] + " (" + maHangs[i] + ")" + tonInfo + ":"));
            fields[i] = new JTextField(String.valueOf(goiYTong[i]));
            p.add(fields[i]);
        }

        if (JOptionPane.showConfirmDialog(this, p,
                "Buồng phòng: Nhập TỔNG số lượng vật tư tất cả các phòng đã dùng",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        int[] tongSoLuong = new int[maHangs.length];
        int tongAll = 0;
        for (int i = 0; i < maHangs.length; i++) {
            String raw = fields[i].getText().trim();
            int sl;
            try {
                sl = raw.isEmpty() ? 0 : Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số lượng của " + tenThucTe[i] + " phải là số nguyên.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (sl < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng của " + tenThucTe[i] + " không được âm.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            VatTuKho vt = vatTuMap.get(maHangs[i]);
            if (vt != null && sl > vt.getTonKho()) {
                JOptionPane.showMessageDialog(this,
                    "Tổng xuất " + tenThucTe[i] + " (" + sl + ") vượt quá tồn kho hiện tại (" + vt.getTonKho() + ")!",
                    "Không đủ tồn kho", JOptionPane.ERROR_MESSAGE);
                return;
            }
            tongSoLuong[i] = sl;
            tongAll += sl;
        }

        if (tongAll == 0) {
            JOptionPane.showMessageDialog(this, "Chưa có vật tư nào có số lượng > 0 để báo cáo xuống kho.");
            return;
        }

        try {
            StringBuilder tomTat = new StringBuilder("Đã báo xuống kho TỔNG vật tư tất cả các phòng đã sử dụng:\n");
            for (int i = 0; i < maHangs.length; i++) {
                if (tongSoLuong[i] > 0) {
                    khoDAO.xuatVatTuSuDung("", "TAT_CA", maHangs[i], tenThucTe[i], tongSoLuong[i], 0.0, "BUONG_PHONG");
                    tomTat.append("- ").append(tenThucTe[i]).append(": ").append(tongSoLuong[i]).append("\n");
                }
            }
            JOptionPane.showMessageDialog(this, tomTat.toString(), "Báo tổng vật tư thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi ghi nhận vật tư xuống kho: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int timSoNguoiTrongPhong(String soPhong) {
        try {
            java.time.LocalDate ngayXem = null;
            try {
                ngayXem = java.time.LocalDate.parse(txtNgayXem.getText().trim());
            } catch (Exception ignored) {
            }
            List<PhieuDatPhong> dsPhieu = phieuDAO.layTatCa();
            for (PhieuDatPhong ph : dsPhieu) {
                if (ph.getTrangThai() == TrangThaiDatPhong.DA_NHAN_PHONG) {
                    Integer sl = laySoNguoiTuChiTiet(ph, soPhong);
                    if (sl != null) return sl;
                }
            }
            if (ngayXem != null) {
                for (PhieuDatPhong ph : dsPhieu) {
                    if ((ph.getTrangThai() == TrangThaiDatPhong.DA_XAC_NHAN
                            || ph.getTrangThai() == TrangThaiDatPhong.DANG_XU_LY)
                            && ph.getNgayNhan() != null && ph.getNgayTra() != null
                            && !ngayXem.isBefore(ph.getNgayNhan())
                            && ngayXem.isBefore(ph.getNgayTra())) {
                        Integer sl = laySoNguoiTuChiTiet(ph, soPhong);
                        if (sl != null) return sl;
                    }
                }
            }
            for (PhieuDatPhong ph : dsPhieu) {
                if (ph.getTrangThai() == TrangThaiDatPhong.DA_XAC_NHAN
                        || ph.getTrangThai() == TrangThaiDatPhong.DANG_XU_LY) {
                    Integer sl = laySoNguoiTuChiTiet(ph, soPhong);
                    if (sl != null) return sl;
                }
            }
        } catch (Exception ignored) {
        }
        return 2;
    }

    private Integer laySoNguoiTuChiTiet(PhieuDatPhong ph, String soPhong) {
        if (ph.getChiTietList() == null) return null;
        for (ChiTietDatPhong ct : ph.getChiTietList()) {
            if (soPhong.equals(ct.getSoPhong())) {
                int tong = ct.getSoNguoiLon() + ct.getSoTreEm();
                if (tong > 0) return tong;
            }
        }
        return null;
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

    private void moDialogQuanLyThietBiPhong() {
        int r = bang.getSelectedRow();
        if (r < 0 || r >= dsHienThi.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng trên sơ đồ để xem/quản lý thiết bị.");
            return;
        }
        Phong phong = dsHienThi.get(r);
        String soPhong = phong.getSoPhong();
        hms.dao.ThietBiPhongDAO tbDAO = new hms.dao.ThietBiPhongDAO();

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Danh sách thiết bị Phòng " + soPhong + " (" + hms.model.LoaiPhong.tenTiengViet(phong.getMaLoai()) + ")",
                Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(960, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(8, 8));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pnlTop.setBackground(ThemeHMS.BG_LIGHT);
        JComboBox<String> cbNhomLoc = new JComboBox<>();
        cbNhomLoc.addItem("Tất cả nhóm");
        for (hms.model.NhomThietBi n : hms.model.NhomThietBi.values()) {
            cbNhomLoc.addItem(n.getTen());
        }
        JButton btnThemTB = new JButton("Thêm thiết bị");
        JButton btnSuaTB = new JButton("Sửa / Tuổi thọ");
        JButton btnXoaTB = new JButton("Xóa thiết bị");
        ThemeHMS.styleSuccessButton(btnThemTB);
        ThemeHMS.stylePrimaryButton(btnSuaTB);
        ThemeHMS.styleDangerButton(btnXoaTB);

        pnlTop.add(new JLabel("Nhóm thiết bị:"));
        pnlTop.add(cbNhomLoc);
        pnlTop.add(btnThemTB);
        pnlTop.add(btnSuaTB);
        pnlTop.add(btnXoaTB);
        dlg.add(pnlTop, BorderLayout.NORTH);

        DefaultTableModel modelTB = new DefaultTableModel(
            new String[]{"Mã TB", "Nhóm", "Tên thiết bị", "SL", "Giá mua mới", "Ngày mua", "Tuổi thọ", "% hao mòn", "Giá trị còn lại", "Tình trạng"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblTB = new JTable(modelTB);
        ThemeHMS.styleTable(tblTB);
        tblTB.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dlg.add(new JScrollPane(tblTB), BorderLayout.CENTER);

        final List<hms.model.ThietBiPhong> dsTBHienThi = new ArrayList<>();
        Runnable taiTB = () -> {
            modelTB.setRowCount(0);
            dsTBHienThi.clear();
            int idxLoc = cbNhomLoc.getSelectedIndex();
            hms.model.NhomThietBi nhomLoc = idxLoc <= 0 ? null : hms.model.NhomThietBi.values()[idxLoc - 1];
            java.time.LocalDate homNay = java.time.LocalDate.now();
            try {
                for (hms.model.ThietBiPhong tb : tbDAO.layTheoPhong(soPhong)) {
                    if (nhomLoc != null && tb.getNhomThietBi() != nhomLoc) continue;
                    dsTBHienThi.add(tb);
                    modelTB.addRow(new Object[]{
                        tb.getMaThietBi(),
                        tb.getNhomThietBi().getTen(),
                        tb.getTenThietBi(),
                        tb.getSoLuong(),
                        String.format("%,.0f đ", tb.getGiaMuaMoi()),
                        tb.getNgayMua(),
                        tb.getTuoiThoNam() + " năm",
                        String.format("%.1f%%", tb.tinhPhanTramHaoMon(homNay)),
                        String.format("%,.0f đ", tb.tinhGiaTriConLai(homNay)),
                        tb.getTinhTrang().getMoTa()
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi tải thiết bị phòng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        };

        cbNhomLoc.addActionListener(e -> taiTB.run());

        btnThemTB.addActionListener(e -> {
            JComboBox<hms.model.NhomThietBi> cbNhom = new JComboBox<>(hms.model.NhomThietBi.values());
            JTextField txtTen = new JTextField();
            JTextField txtSL = new JTextField("1");
            JTextField txtGia = new JTextField("1000000");
            JTextField txtNgayMua = new JTextField(java.time.LocalDate.now().toString());
            JTextField txtTuoiTho = new JTextField(String.valueOf(hms.model.NhomThietBi.DIEN_TU.getTuoiThoMacDinhNam()));
            cbNhom.addActionListener(ev -> {
                hms.model.NhomThietBi chon = (hms.model.NhomThietBi) cbNhom.getSelectedItem();
                if (chon != null) {
                    txtTuoiTho.setText(String.valueOf(chon.getTuoiThoMacDinhNam()));
                }
            });

            JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
            form.add(new JLabel("Phòng:")); form.add(new JLabel(soPhong));
            form.add(new JLabel("Nhóm thiết bị (*):")); form.add(cbNhom);
            form.add(new JLabel("Tên thiết bị (*):")); form.add(txtTen);
            form.add(new JLabel("Số lượng (*):")); form.add(txtSL);
            form.add(new JLabel("Giá mua mới (đ) (*):")); form.add(txtGia);
            form.add(new JLabel("Ngày mua (yyyy-MM-dd) (*):")); form.add(txtNgayMua);
            form.add(new JLabel("Tuổi thọ (năm) (*):")); form.add(txtTuoiTho);

            if (JOptionPane.showConfirmDialog(dlg, form, "Thêm thiết bị vào Phòng " + soPhong, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String ten = txtTen.getText().trim();
                    if (ten.isEmpty()) {
                        JOptionPane.showMessageDialog(dlg, "Tên thiết bị không được để trống!");
                        return;
                    }
                    int sl = Integer.parseInt(txtSL.getText().trim());
                    java.math.BigDecimal gia = new java.math.BigDecimal(txtGia.getText().trim());
                    java.time.LocalDate ngayMua = java.time.LocalDate.parse(txtNgayMua.getText().trim());
                    if (ngayMua.isAfter(java.time.LocalDate.now())) {
                        JOptionPane.showMessageDialog(dlg, "Ngày mua thiết bị phải là hôm nay hoặc trong quá khứ!", "Ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int tuoiTho = Integer.parseInt(txtTuoiTho.getText().trim());
                    if (sl <= 0 || tuoiTho <= 0 || gia.compareTo(java.math.BigDecimal.ZERO) < 0) {
                        JOptionPane.showMessageDialog(dlg, "Số lượng > 0, Tuổi thọ > 0 và Giá mua >= 0!");
                        return;
                    }
                    String maMoi = "TB" + soPhong + "_" + java.util.UUID.randomUUID().toString().substring(0, 5).toUpperCase();
                    hms.model.ThietBiPhong tbMoi = new hms.model.ThietBiPhong(
                        maMoi, soPhong, (hms.model.NhomThietBi) cbNhom.getSelectedItem(),
                        ten, gia, ngayMua, tuoiTho, sl, hms.model.TinhTrangThietBi.BINH_THUONG
                    );
                    tbDAO.them(tbMoi);
                    taiTB.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Dữ liệu không hợp lệ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSuaTB.addActionListener(e -> {
            int rowTB = tblTB.getSelectedRow();
            if (rowTB < 0 || rowTB >= dsTBHienThi.size()) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng chọn một thiết bị để sửa.");
                return;
            }
            hms.model.ThietBiPhong tb = dsTBHienThi.get(rowTB);
            JComboBox<hms.model.NhomThietBi> cbNhom = new JComboBox<>(hms.model.NhomThietBi.values());
            cbNhom.setSelectedItem(tb.getNhomThietBi());
            JTextField txtTen = new JTextField(tb.getTenThietBi());
            JTextField txtSL = new JTextField(String.valueOf(tb.getSoLuong()));
            JTextField txtGia = new JTextField(String.valueOf(tb.getGiaMuaMoi().longValue()));
            JTextField txtNgayMua = new JTextField(tb.getNgayMua().toString());
            JTextField txtTuoiTho = new JTextField(String.valueOf(tb.getTuoiThoNam()));
            JComboBox<hms.model.TinhTrangThietBi> cbTT = new JComboBox<>(hms.model.TinhTrangThietBi.values());
            cbTT.setSelectedItem(tb.getTinhTrang());

            JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
            form.add(new JLabel("Mã thiết bị:")); form.add(new JLabel(tb.getMaThietBi() + " (Phòng " + soPhong + ")"));
            form.add(new JLabel("Nhóm thiết bị (*):")); form.add(cbNhom);
            form.add(new JLabel("Tên thiết bị (*):")); form.add(txtTen);
            form.add(new JLabel("Số lượng (*):")); form.add(txtSL);
            form.add(new JLabel("Giá mua mới (đ) (*):")); form.add(txtGia);
            form.add(new JLabel("Ngày mua (yyyy-MM-dd) (*):")); form.add(txtNgayMua);
            form.add(new JLabel("Tuổi thọ (năm) (*):")); form.add(txtTuoiTho);
            form.add(new JLabel("Tình trạng:")); form.add(cbTT);

            if (JOptionPane.showConfirmDialog(dlg, form, "Sửa thiết bị & Tuổi thọ — " + tb.getMaThietBi(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String ten = txtTen.getText().trim();
                    if (ten.isEmpty()) {
                        JOptionPane.showMessageDialog(dlg, "Tên thiết bị không được để trống!");
                        return;
                    }
                    int sl = Integer.parseInt(txtSL.getText().trim());
                    java.math.BigDecimal gia = new java.math.BigDecimal(txtGia.getText().trim());
                    java.time.LocalDate ngayMua = java.time.LocalDate.parse(txtNgayMua.getText().trim());
                    if (ngayMua.isAfter(java.time.LocalDate.now())) {
                        JOptionPane.showMessageDialog(dlg, "Ngày mua thiết bị phải là hôm nay hoặc trong quá khứ!", "Ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int tuoiTho = Integer.parseInt(txtTuoiTho.getText().trim());
                    if (sl <= 0 || tuoiTho <= 0 || gia.compareTo(java.math.BigDecimal.ZERO) < 0) {
                        JOptionPane.showMessageDialog(dlg, "Số lượng > 0, Tuổi thọ > 0 và Giá mua >= 0!");
                        return;
                    }
                    tb.setNhomThietBi((hms.model.NhomThietBi) cbNhom.getSelectedItem());
                    tb.setTenThietBi(ten);
                    tb.setSoLuong(sl);
                    tb.setGiaMuaMoi(gia);
                    tb.setNgayMua(ngayMua);
                    tb.setTuoiThoNam(tuoiTho);
                    tb.setTinhTrang((hms.model.TinhTrangThietBi) cbTT.getSelectedItem());
                    tbDAO.sua(tb);
                    taiTB.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Lỗi cập nhật thiết bị: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnXoaTB.addActionListener(e -> {
            int rowTB = tblTB.getSelectedRow();
            if (rowTB < 0 || rowTB >= dsTBHienThi.size()) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng chọn một thiết bị để xóa.");
                return;
            }
            hms.model.ThietBiPhong tb = dsTBHienThi.get(rowTB);
            if (JOptionPane.showConfirmDialog(dlg,
                    "Xóa thiết bị \"" + tb.getTenThietBi() + "\" khỏi Phòng " + soPhong + "?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    tbDAO.xoa(tb.getMaThietBi());
                    taiTB.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Lỗi xóa thiết bị: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        taiTB.run();
        dlg.setVisible(true);
    }
}
