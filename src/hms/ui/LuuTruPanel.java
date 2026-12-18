package hms.ui;

import hms.controller.DatPhongController;
import hms.controller.LuuTruController;
import hms.dao.KhoHangDAO;
import hms.dao.PhieuDatPhongDAO;
import hms.model.*;
import hms.service.NghiepVuException;
import hms.service.QuanLyLuuTruService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LuuTruPanel extends JPanel {
    private static final DateTimeFormatter FMT_GIO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final LuuTruController luuTruController = new LuuTruController();
    private final DatPhongController datPhongController = new DatPhongController();

    private final DefaultTableModel modelChoCheckIn = new DefaultTableModel(
        new String[]{"Mã phiếu", "Mã KH", "Tên khách hàng", "Số phòng", "Ngày nhận (14:00)", "Ngày trả (12:00)", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblChoCheckIn = new JTable(modelChoCheckIn);
    private List<PhieuDatPhong> dsChoCheckIn = new ArrayList<>();

    private final DefaultTableModel modelLuuTru = new DefaultTableModel(
        new String[]{"Mã lưu trú", "Mã phiếu", "Số phòng", "Nhận thực tế", "Trả dự kiến", "Thẻ khóa", "Trạng thái"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblLuuTru = new JTable(modelLuuTru);
    private List<LuuTru> dsLuuTru = Collections.emptyList();

    public LuuTruPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeHMS.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Phần trên: Danh sách phiếu/phòng chờ Check-in (Chấp nhận / Từ chối)
        JPanel panelCho = new JPanel(new BorderLayout(4, 4));
        panelCho.setBackground(ThemeHMS.BG_LIGHT);
        panelCho.setBorder(BorderFactory.createTitledBorder("Danh sách phòng chờ Check-in (DA_XAC_NHAN)"));
        JPanel topCho = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topCho.setBackground(ThemeHMS.BG_LIGHT);
        JButton btnChapNhan = new JButton("Chấp nhận Check-in (UC-14)");
        JButton btnTuChoi = new JButton("Từ chối Check-in");
        JButton btnTaiLai = new JButton("Tải lại");
        ThemeHMS.styleSuccessButton(btnChapNhan);
        ThemeHMS.styleDangerButton(btnTuChoi);
        ThemeHMS.styleSecondaryButton(btnTaiLai);
        btnChapNhan.addActionListener(e -> xuLyChapNhanCheckIn());
        btnTuChoi.addActionListener(e -> xuLyTuChoiCheckIn());
        btnTaiLai.addActionListener(e -> taiDanhSach());
        topCho.add(btnChapNhan);
        topCho.add(btnTuChoi);
        topCho.add(btnTaiLai);
        panelCho.add(topCho, BorderLayout.NORTH);

        ThemeHMS.styleTable(tblChoCheckIn);
        tblChoCheckIn.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelCho.add(new JScrollPane(tblChoCheckIn), BorderLayout.CENTER);

        // Phần dưới: Danh sách đang lưu trú & Check-out
        JPanel panelO = new JPanel(new BorderLayout(4, 4));
        panelO.setBackground(ThemeHMS.BG_LIGHT);
        panelO.setBorder(BorderFactory.createTitledBorder("Khách đang lưu trú (DANG_O)"));
        JPanel topO = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topO.setBackground(ThemeHMS.BG_LIGHT);
        JButton btnCheckOut = new JButton("Check-out & Hóa đơn (UC-17/37)");
        JButton btnDoiPhong = new JButton("Đổi phòng (UC-15)");
        JButton btnGiaHan = new JButton("Gia hạn (UC-16)");
        JButton btnGoiThem = new JButton("Khách gọi thêm đồ");
        ThemeHMS.styleGoldButton(btnCheckOut);
        ThemeHMS.stylePrimaryButton(btnDoiPhong);
        ThemeHMS.styleSecondaryButton(btnGiaHan);
        ThemeHMS.styleSuccessButton(btnGoiThem);
        btnCheckOut.addActionListener(e -> xuLyCheckOut());
        btnDoiPhong.addActionListener(e -> xuLyDoiPhong());
        btnGiaHan.addActionListener(e -> xuLyGiaHan());
        btnGoiThem.addActionListener(e -> xuLyKhachGoiThem());
        topO.add(btnCheckOut);
        topO.add(btnDoiPhong);
        topO.add(btnGiaHan);
        topO.add(btnGoiThem);
        panelO.add(topO, BorderLayout.NORTH);

        ThemeHMS.styleTable(tblLuuTru);
        tblLuuTru.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelO.add(new JScrollPane(tblLuuTru), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelCho, panelO);
        split.setResizeWeight(0.45);
        add(split, BorderLayout.CENTER);

        taiDanhSach();
    }

    public void taiDanhSach() {
        modelChoCheckIn.setRowCount(0);
        modelLuuTru.setRowCount(0);
        dsChoCheckIn.clear();
        try {
            java.util.Map<String, String> tenKHMap = new java.util.HashMap<>();
            for (KhachHang kh : datPhongController.timKhachHang("")) {
                tenKHMap.put(kh.getMaKH(), kh.getHoTen());
            }
            List<PhieuDatPhong> tatCaPhieu = datPhongController.layDanhSachPhieu();
            for (PhieuDatPhong p : tatCaPhieu) {
                if (p.getTrangThai() == TrangThaiDatPhong.DA_XAC_NHAN) {
                    dsChoCheckIn.add(p);
                    String tenKH = tenKHMap.getOrDefault(p.getMaKH(), "");
                    modelChoCheckIn.addRow(new Object[]{
                        p.getMaPhieu(), p.getMaKH(), tenKH, ghepSoPhong(p),
                        p.getNgayNhan() + " 14:00", p.getNgayTra() + " 12:00", p.getTrangThai()
                    });
                }
            }
            dsLuuTru = luuTruController.layDanhSachDangO();
            for (LuuTru lt : dsLuuTru) {
                String soPhong = "";
                for (PhieuDatPhong p : tatCaPhieu) {
                    if (p.getMaPhieu().equals(lt.getMaPhieu())) {
                        soPhong = ghepSoPhong(p);
                        break;
                    }
                }
                modelLuuTru.addRow(new Object[]{
                    lt.getMaLuuTru(), lt.getMaPhieu(), soPhong,
                    lt.getThoiGianNhanThucTe() != null ? lt.getThoiGianNhanThucTe().format(FMT_GIO) : "",
                    lt.getThoiGianTraDuKien() != null ? lt.getThoiGianTraDuKien().format(FMT_GIO) : "",
                    lt.getSoTheKhoa(), lt.getTrangThai()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Không tải được dữ liệu Lưu trú / Check-in từ CSDL:\n" + ex.getMessage(),
                "Lỗi kết nối DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String ghepSoPhong(PhieuDatPhong p) {
        StringBuilder sb = new StringBuilder();
        for (ChiTietDatPhong ct : p.getChiTietList()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(ct.getSoPhong());
        }
        return sb.toString();
    }

    private void xuLyChapNhanCheckIn() {
        int row = tblChoCheckIn.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu/phòng trong danh sách chờ Check-in.");
            return;
        }
        PhieuDatPhong target = dsChoCheckIn.get(row);
        String soPhongStr = ghepSoPhong(target);
        String defaultKey = soPhongStr.isEmpty() ? "K101" : "K" + soPhongStr.replace(", ", "-K");
        JTextField txtTheKhoa = new JTextField(defaultKey);
        JTextField txtTenKhachCung = new JTextField();
        JTextField txtNamSinh = new JTextField("1998");
        JTextField txtGiayTo = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Mã phiếu (Phòng " + soPhongStr + "):")); panel.add(new JLabel(target.getMaPhieu()));
        panel.add(new JLabel("Thời gian Check-in:")); panel.add(new JLabel(LocalDateTime.now().format(FMT_GIO)));
        panel.add(new JLabel("Số thẻ / chìa khóa:")); panel.add(txtTheKhoa);
        panel.add(new JLabel("Khách ở cùng (tùy chọn - Họ tên):")); panel.add(txtTenKhachCung);
        panel.add(new JLabel("Năm sinh khách ở cùng:")); panel.add(txtNamSinh);
        panel.add(new JLabel("Số CCCD/Passport khách ở cùng:")); panel.add(txtGiayTo);

        if (JOptionPane.showConfirmDialog(this, panel, "Chấp nhận Check-in (UC-14)", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            List<KhachOCung> khachOCungs = new ArrayList<>();
            if (!txtTenKhachCung.getText().trim().isEmpty()) {
                int ns = Integer.parseInt(txtNamSinh.getText().trim());
                khachOCungs.add(new KhachOCung(null, txtTenKhachCung.getText().trim(), ns, "CCCD", txtGiayTo.getText().trim()));
            }
            LuuTru lt = luuTruController.checkIn(target, khachOCungs, txtTheKhoa.getText().trim());
            KhachHang khCheckIn = new hms.dao.KhachHangDAO().timTheoMa(target.getMaKH());
            HoaDon hdPhong = new QuanLyLuuTruService().lapHoaDonTienPhongCheckIn(lt, target, khCheckIn, HinhThucThanhToan.TIEN_MAT);
            String htmlPhong = "<html><body style='font-family:sans-serif;padding:16px;'>" +
                "<h2>HÓA ĐƠN THANH TOÁN TIỀN PHÒNG (CHECK-IN)</h2>" +
                "<p><b>Mã HĐ:</b> " + hdPhong.getMaHD() + " | <b>Lưu trú:</b> " + lt.getMaLuuTru() + "</p>" +
                "<p><b>Tiền phòng:</b> " + String.format("%,.0f đ", hdPhong.getTienPhong()) + "</p>" +
                "<p><b>Giảm hạng khách:</b> -" + String.format("%,.0f đ", hdPhong.getGiamGiaHangKhach()) +
                " | <b>VAT (10%):</b> " + String.format("%,.0f đ", hdPhong.getVat()) + "</p>" +
                "<p><b>Đã trừ tiền cọc:</b> -" + String.format("%,.0f đ", hdPhong.getTienDaCoc()) + "</p>" +
                "<h3>ĐÃ THANH TOÁN FULL TIỀN PHÒNG: " + String.format("%,.0f đ", hdPhong.getTongThanhToan()) + "</h3>" +
                "</body></html>";
            new PrintPreviewDialog(SwingUtilities.getWindowAncestor(this), "Hóa đơn tiền phòng (Check-in)", htmlPhong).setVisible(true);
            taiDanhSach();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi Check-in", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyTuChoiCheckIn() {
        int row = tblChoCheckIn.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu/phòng muốn từ chối.");
            return;
        }
        PhieuDatPhong target = dsChoCheckIn.get(row);
        String lyDo = JOptionPane.showInputDialog(this, "Nhập lý do từ chối Check-in (tối thiểu 5 ký tự):");
        if (lyDo == null) return;
        try {
            datPhongController.huyPhieu(target, lyDo);
            JOptionPane.showMessageDialog(this, "Đã từ chối Check-in và trả phòng về trạng thái TRONG.");
            taiDanhSach();
        } catch (NghiepVuException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi từ chối", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyCheckOut() {
        int row = tblLuuTru.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hồ sơ đang lưu trú.");
            return;
        }
        LuuTru lt = dsLuuTru.get(row);
        PhieuDatPhong phieu;
        KhachHang kh;
        double cocDaNhan;
        double tienGoiThem;
        java.math.BigDecimal denBuMacDinh = java.math.BigDecimal.ZERO;
        try {
            phieu = null;
            for (PhieuDatPhong item : datPhongController.layDanhSachPhieu()) {
                if (item.getMaPhieu().equals(lt.getMaPhieu())) {
                    phieu = item;
                    break;
                }
            }
            if (phieu == null) throw new NghiepVuException("Không tìm thấy phiếu đặt phòng gốc.");
            kh = new hms.dao.KhachHangDAO().timTheoMa(phieu.getMaKH());
            cocDaNhan = new PhieuDatPhongDAO().tongTienDaCoc(phieu.getMaPhieu());
            tienGoiThem = new KhoHangDAO().tongTienGoiThem(lt.getMaLuuTru());
            hms.service.ThietBiService tbService = new hms.service.ThietBiService();
            java.time.LocalDate homNay = java.time.LocalDate.now();
            if (phieu.getChiTietList() != null) {
                for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                    denBuMacDinh = denBuMacDinh.add(tbService.tinhTongDenBuTuDB(ct.getSoPhong(), homNay));
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải thông tin hóa đơn: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final KhachHang khFinal = kh;
        final PhieuDatPhong phieuFinal = phieu;
        double tyLeHang = (khFinal != null && khFinal.getHangKhach() != null) ? khFinal.getHangKhach().getTyLeGiam() : 0.0;

        double tienPhong = phieu.tinhTongTienPhongDuKien();
        double giaMotDem = phieu.tinhSoDem() > 0 ? tienPhong / phieu.tinhSoDem() : tienPhong;
        double phuThuMuon = QuanLyLuuTruService.tinhPhuThuTraMuon(lt.getThoiGianTraDuKien(), LocalDateTime.now(), giaMotDem);

        JTextField txtDV = new JTextField(String.valueOf((long) tienGoiThem));
        JTextField txtDenBu = new JTextField(String.valueOf(denBuMacDinh.longValue()));
        JTextField txtPhuPhi = new JTextField("0");
        JTextField txtKM = new JTextField("0");
        JLabel lblTongTamTinh = new JLabel();
        JTextField txtThanhToan = new JTextField();
        JComboBox<HinhThucThanhToan> cbHT = new JComboBox<>(HinhThucThanhToan.values());

        Runnable capNhatTong = () -> {
            try {
                HoaDon tam = new HoaDon();
                tam.setTienPhong(0);
                tam.setTienDichVu(Double.parseDouble(txtDV.getText().trim()));
                tam.setTienDenBu(Double.parseDouble(txtDenBu.getText().trim()));
                tam.setPhuPhi(Double.parseDouble(txtPhuPhi.getText().trim()) + phuThuMuon);
                tam.setTienDaCoc(0);
                tam.tinhTong(tyLeHang, Double.parseDouble(txtKM.getText().trim()));
                lblTongTamTinh.setText(String.format("%,.0f đ (đã gồm VAT 10%%; tiền phòng đã thu lúc Check-in)", tam.getTongThanhToan()));
                txtThanhToan.setText(String.valueOf(tam.getTongThanhToan().longValue()));
            } catch (NumberFormatException ignored) {
                lblTongTamTinh.setText("Số không hợp lệ");
            }
        };
        capNhatTong.run();

        JButton btnTinhLai = new JButton("Tính lại tổng tiền");
        ThemeHMS.styleSecondaryButton(btnTinhLai);
        btnTinhLai.addActionListener(e -> capNhatTong.run());

        JButton btnKiemTraThietBi = new JButton("Kiểm tra thiết bị (BR-19)");
        ThemeHMS.styleGoldButton(btnKiemTraThietBi);
        btnKiemTraThietBi.addActionListener(e -> moDialogKiemTraThietBi(phieuFinal, txtDenBu, capNhatTong));

        JPanel pnlDenBu = new JPanel(new BorderLayout(4, 0));
        pnlDenBu.add(txtDenBu, BorderLayout.CENTER);
        pnlDenBu.add(btnKiemTraThietBi, BorderLayout.EAST);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Tiền phòng (đã thanh toán lúc Check-in):")); p.add(new JLabel(String.format("%,.0f đ", tienPhong)));
        String tenHang = (khFinal != null && khFinal.getHangKhach() != null) ? khFinal.getHangKhach().name() : "THUONG";
        p.add(new JLabel("Hạng khách (" + tenHang + "):")); p.add(new JLabel(String.format("Giảm %.0f%%", tyLeHang * 100)));
        p.add(new JLabel("Tiền dịch vụ (đ):")); p.add(txtDV);
        p.add(new JLabel("Tiền đền bù thiết bị (đ):")); p.add(pnlDenBu);
        p.add(new JLabel("Phụ thu trả muộn (tự động):")); p.add(new JLabel(String.format("%,.0f đ", phuThuMuon)));
        p.add(new JLabel("Phụ phí phát sinh khác (đ):")); p.add(txtPhuPhi);
        p.add(new JLabel("Khuyến mãi (tỷ lệ 0.0 - 0.3):")); p.add(txtKM);
        p.add(new JLabel("Tiền đã cọc (đã trừ lúc Check-in):")); p.add(new JLabel(String.format("%,.0f đ", cocDaNhan)));
        p.add(btnTinhLai); p.add(lblTongTamTinh);
        p.add(new JLabel("Số tiền khách thanh toán (đ):")); p.add(txtThanhToan);
        p.add(new JLabel("Hình thức thanh toán:")); p.add(cbHT);

        if (JOptionPane.showConfirmDialog(this, p, "Check-out & Lập hóa đơn (BR-12)", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                HoaDon hd = luuTruController.checkOut(
                    lt, phieu, khFinal,
                    Double.parseDouble(txtDV.getText().trim()),
                    Double.parseDouble(txtDenBu.getText().trim()),
                    Double.parseDouble(txtPhuPhi.getText().trim()),
                    Double.parseDouble(txtKM.getText().trim()),
                    Double.parseDouble(txtThanhToan.getText().trim()),
                    (HinhThucThanhToan) cbHT.getSelectedItem()
                );
                String html = "<html><body style='font-family:sans-serif;padding:16px;'>" +
                    "<h2>HÓA ĐƠN THANH TOÁN</h2>" +
                    "<p><b>Mã HĐ:</b> " + hd.getMaHD() + " | <b>Lưu trú:</b> " + hd.getMaLuuTru() + "</p>" +
                    "<p>Tiền phòng: " + String.format("%,.0f đ", hd.getTienPhong()) + "</p>" +
                    "<p>Dịch vụ: " + String.format("%,.0f đ", hd.getTienDichVu()) + " | Đền bù: " + String.format("%,.0f đ", hd.getTienDenBu()) + "</p>" +
                    "<p>Phụ phí: " + String.format("%,.0f đ", hd.getPhuPhi()) + " | Giảm hạng khách: -" + String.format("%,.0f đ", hd.getGiamGiaHangKhach()) + "</p>" +
                    "<p>Giảm khuyến mãi: -" + String.format("%,.0f đ", hd.getGiamGiaKhuyenMai()) + " | VAT (10%): " + String.format("%,.0f đ", hd.getVat()) + "</p>" +
                    "<p>Đã cọc: -" + String.format("%,.0f đ", hd.getTienDaCoc()) + "</p>" +
                    "<h3>Tổng thanh toán: " + String.format("%,.0f đ", hd.getTongThanhToan()) + "</h3>" +
                    "<p>Đã trả: " + String.format("%,.0f đ", hd.getDaThanhToan()) + " | Trạng thái: <b>" + hd.getTrangThai() + "</b></p>" +
                    "</body></html>";
                new PrintPreviewDialog(SwingUtilities.getWindowAncestor(this), "Hóa đơn Check-out", html).setVisible(true);
                taiDanhSach();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi Check-out", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLyDoiPhong() {
        int row = tblLuuTru.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một hồ sơ đang lưu trú để đổi phòng.");
            return;
        }
        String phongCu = JOptionPane.showInputDialog(this, "Nhập số phòng hiện tại cần đổi:");
        if (phongCu == null || phongCu.trim().isEmpty()) return;
        String phongMoi = JOptionPane.showInputDialog(this, "Nhập số phòng mới (đang TRONG):");
        if (phongMoi == null || phongMoi.trim().isEmpty()) return;
        String lyDo = JOptionPane.showInputDialog(this, "Nhập lý do đổi phòng:");
        if (lyDo == null) return;
        try {
            new QuanLyLuuTruService().doiPhong(dsLuuTru.get(row), phongCu.trim(), phongMoi.trim(), lyDo);
            JOptionPane.showMessageDialog(this, "Đổi phòng thành công!");
            taiDanhSach();
        } catch (NghiepVuException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi đổi phòng", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyKhachGoiThem() {
        int row = tblLuuTru.getSelectedRow();
        if (row < 0 || row >= dsLuuTru.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một khách đang lưu trú.");
            return;
        }
        LuuTru lt = dsLuuTru.get(row);
        Object valPhong = modelLuuTru.getValueAt(row, 2);
        String soPhong = valPhong != null ? valPhong.toString().trim() : "";

        KhoHangDAO khoHangDAO = new KhoHangDAO();
        List<VatTuKho> dsHang;
        try {
            dsHang = khoHangDAO.layTatCa();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách hàng từ kho: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (dsHang == null || dsHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kho hàng hiện đang trống.");
            return;
        }

        JComboBox<VatTuKho> cbHang = new JComboBox<>(dsHang.toArray(new VatTuKho[0]));
        cbHang.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof VatTuKho) {
                    VatTuKho v = (VatTuKho) value;
                    setText(v.getMaHang() + " - " + v.getTenHang() + " (Tồn: " + v.getTonKho() + " " + v.getDonVi() + ")");
                }
                return this;
            }
        });
        JTextField txtSoLuong = new JTextField("1");
        JTextField txtDonGia = new JTextField("20000");

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Mã lưu trú / Phòng:"));
        p.add(new JLabel(lt.getMaLuuTru() + (soPhong.isEmpty() ? "" : " (Phòng " + soPhong + ")")));
        p.add(new JLabel("Chọn mặt hàng:"));
        p.add(cbHang);
        p.add(new JLabel("Số lượng:"));
        p.add(txtSoLuong);
        p.add(new JLabel("Đơn giá bán (đ):"));
        p.add(txtDonGia);

        if (JOptionPane.showConfirmDialog(this, p, "Khách gọi thêm đồ", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        VatTuKho vt = (VatTuKho) cbHang.getSelectedItem();
        if (vt == null) return;

        try {
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            double donGia = Double.parseDouble(txtDonGia.getText().trim());
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (donGia < 0) {
                JOptionPane.showMessageDialog(this, "Đơn giá bán không được âm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (sl > vt.getTonKho()) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng xuất (" + sl + ") vượt quá tồn kho hiện tại (" + vt.getTonKho() + ").",
                        "Không đủ tồn kho", JOptionPane.ERROR_MESSAGE);
                return;
            }
            khoHangDAO.xuatVatTuSuDung(lt.getMaLuuTru(), soPhong, vt.getMaHang(), vt.getTenHang(), sl, donGia, "GOI_THEM");
            JOptionPane.showMessageDialog(this,
                    String.format("Đã ghi nhận %d %s \"%s\" (%,.0f đ) cho lưu trú %s.",
                            sl, vt.getDonVi(), vt.getTenHang(), sl * donGia, lt.getMaLuuTru()),
                    "Ghi nhận gọi thêm đồ", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng (số nguyên) và đơn giá hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật kho / lưu chi phí gọi thêm: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyGiaHan() {
        int row = tblLuuTru.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một hồ sơ đang lưu trú để gia hạn.");
            return;
        }
        LuuTru lt = dsLuuTru.get(row);
        String ngayStr = JOptionPane.showInputDialog(this, "Nhập ngày trả mới (yyyy-MM-dd):");
        if (ngayStr == null || ngayStr.trim().isEmpty()) return;
        try {
            PhieuDatPhong phieu = null;
            for (PhieuDatPhong item : datPhongController.layDanhSachPhieu()) {
                if (item.getMaPhieu().equals(lt.getMaPhieu())) { phieu = item; break; }
            }
            if (phieu == null) throw new NghiepVuException("Không tìm thấy phiếu gốc.");
            new QuanLyLuuTruService().giaHan(lt, phieu, java.time.LocalDate.parse(ngayStr.trim()));
            JOptionPane.showMessageDialog(this, "Gia hạn thành công đến " + ngayStr.trim() + "!");
            taiDanhSach();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi gia hạn", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moDialogKiemTraThietBi(PhieuDatPhong phieu, JTextField txtDenBu, Runnable capNhatTong) {
        try {
            hms.dao.ThietBiPhongDAO tbDAO = new hms.dao.ThietBiPhongDAO();
            List<ThietBiPhong> ds = new ArrayList<>();
            if (phieu.getChiTietList() != null) {
                for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                    ds.addAll(tbDAO.layTheoPhong(ct.getSoPhong()));
                }
            }
            if (ds.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Phòng chưa có danh sách thiết bị.");
                return;
            }
            DefaultTableModel modelTB = new DefaultTableModel(
                new String[]{"Mã TB", "Phòng", "Nhóm", "Tên thiết bị", "Tuổi thọ", "% hao mòn", "SL phòng", "Giá trị còn lại (1 cái, sàn 10%)", "Tình trạng", "SL hỏng/mất"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 8 || column == 9;
                }
            };
            java.time.LocalDate homNay = java.time.LocalDate.now();
            for (ThietBiPhong tb : ds) {
                modelTB.addRow(new Object[]{
                    tb.getMaThietBi(), tb.getSoPhong(), tb.getNhomThietBi().getTen(), tb.getTenThietBi(),
                    tb.getTuoiThoNam() + " năm",
                    String.format("%.1f%%", tb.tinhPhanTramHaoMon(homNay)),
                    tb.getSoLuong(),
                    String.format("%,.0f đ", tb.tinhGiaTriConLai(homNay)),
                    tb.getTinhTrang(),
                    tb.getTinhTrang() == TinhTrangThietBi.BINH_THUONG ? 0 : Math.max(1, tb.getSoLuongHuHong())
                });
            }
            JTable tblTB = new JTable(modelTB);
            ThemeHMS.styleTable(tblTB);
            tblTB.getColumnModel().getColumn(8).setCellEditor(new DefaultCellEditor(new JComboBox<>(TinhTrangThietBi.values())));

            JTextField txtMienGiam = new JTextField("0");
            JPanel pnlMienGiam = new JPanel(new GridLayout(1, 2, 6, 4));
            pnlMienGiam.add(new JLabel("Miễn/giảm bởi Quản lý (% từ 0 đến 100):"));
            pnlMienGiam.add(txtMienGiam);

            JPanel container = new JPanel(new BorderLayout(6, 6));
            JScrollPane spTB = new JScrollPane(tblTB);
            spTB.setPreferredSize(new Dimension(680, 220));
            container.add(spTB, BorderLayout.CENTER);
            container.add(pnlMienGiam, BorderLayout.SOUTH);

            if (JOptionPane.showConfirmDialog(this, container,
                    "Kiểm tra thiết bị phòng & Miễn/giảm Quản lý (BR-19)", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                if (tblTB.isEditing()) tblTB.getCellEditor().stopCellEditing();
                double phanTramGiam = Double.parseDouble(txtMienGiam.getText().trim());
                if (phanTramGiam < 0 || phanTramGiam > 100) {
                    JOptionPane.showMessageDialog(this, "Tỷ lệ miễn/giảm phải từ 0% đến 100%.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                VaiTro nguoiDuyet = PhienDangNhap.getInstance().getVaiTroHienTai();
                if (phanTramGiam > 0 && nguoiDuyet != VaiTro.QUAN_LY && nguoiDuyet != VaiTro.ADMIN) {
                    JTextField txtUserQL = new JTextField();
                    JPasswordField txtPassQL = new JPasswordField();
                    JPanel pnlAuth = new JPanel(new GridLayout(0, 2, 6, 6));
                    pnlAuth.add(new JLabel("Tài khoản Quản lý/Admin:")); pnlAuth.add(txtUserQL);
                    pnlAuth.add(new JLabel("Mật khẩu:")); pnlAuth.add(txtPassQL);
                    if (JOptionPane.showConfirmDialog(this, pnlAuth,
                            "Xác thực Quản lý duyệt miễn/giảm đền bù", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                        return;
                    }
                    nguoiDuyet = new hms.service.AuthService().xacThucQuanLy(
                            txtUserQL.getText(), new String(txtPassQL.getPassword()));
                }

                for (int i = 0; i < ds.size(); i++) {
                    ThietBiPhong tb = ds.get(i);
                    TinhTrangThietBi tt = (TinhTrangThietBi) modelTB.getValueAt(i, 8);
                    int slHong = 0;
                    if (tt != TinhTrangThietBi.BINH_THUONG) {
                        slHong = Integer.parseInt(String.valueOf(modelTB.getValueAt(i, 9)).trim());
                        if (slHong <= 0 || slHong > tb.getSoLuong()) {
                            JOptionPane.showMessageDialog(this,
                                    "Số lượng hỏng/mất của " + tb.getTenThietBi() + " phải từ 1 đến " + tb.getSoLuong() + ".",
                                    "Lỗi số lượng", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                    tb.setTinhTrang(tt);
                    tb.setSoLuongHuHong(slHong);
                    tbDAO.capNhatTinhTrang(tb.getMaThietBi(), tt, slHong);
                }

                hms.service.ThietBiService tbService = new hms.service.ThietBiService();
                java.math.BigDecimal tongGoc = tbService.tinhTongDenBuTheoPhong(ds, homNay);
                java.math.BigDecimal tongThucThu = tbService.apDungMienGiamQuanLy(tongGoc, phanTramGiam / 100.0, nguoiDuyet);
                txtDenBu.setText(String.valueOf(tongThucThu.longValue()));
                capNhatTong.run();
                if (phanTramGiam > 0) {
                    JOptionPane.showMessageDialog(this,
                            String.format("Tiền đền bù gốc: %,.0f đ\nQuản lý đã duyệt giảm %.0f%% -> Còn phải đền bù: %,.0f đ",
                                    tongGoc, phanTramGiam, tongThucThu),
                            "Đã duyệt miễn/giảm đền bù", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi kiểm tra thiết bị: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
