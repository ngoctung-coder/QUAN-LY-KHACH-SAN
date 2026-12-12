package hms.ui;

import hms.controller.DatPhongController;
import hms.controller.LuuTruController;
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
        ThemeHMS.styleGoldButton(btnCheckOut);
        ThemeHMS.stylePrimaryButton(btnDoiPhong);
        ThemeHMS.styleSecondaryButton(btnGiaHan);
        btnCheckOut.addActionListener(e -> xuLyCheckOut());
        btnDoiPhong.addActionListener(e -> xuLyDoiPhong());
        btnGiaHan.addActionListener(e -> xuLyGiaHan());
        topO.add(btnCheckOut);
        topO.add(btnDoiPhong);
        topO.add(btnGiaHan);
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
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải thông tin hóa đơn: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final KhachHang khFinal = kh;
        double tyLeHang = (khFinal != null && khFinal.getHangKhach() != null) ? khFinal.getHangKhach().getTyLeGiam() : 0.0;

        double tienPhong = phieu.tinhTongTienPhongDuKien();
        double giaMotDem = phieu.tinhSoDem() > 0 ? tienPhong / phieu.tinhSoDem() : tienPhong;
        double phuThuMuon = QuanLyLuuTruService.tinhPhuThuTraMuon(lt.getThoiGianTraDuKien(), LocalDateTime.now(), giaMotDem);

        JTextField txtDV = new JTextField("0");
        JTextField txtDenBu = new JTextField("0");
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

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Tiền phòng (đã thanh toán lúc Check-in):")); p.add(new JLabel(String.format("%,.0f đ", tienPhong)));
        String tenHang = (khFinal != null && khFinal.getHangKhach() != null) ? khFinal.getHangKhach().name() : "THUONG";
        p.add(new JLabel("Hạng khách (" + tenHang + "):")); p.add(new JLabel(String.format("Giảm %.0f%%", tyLeHang * 100)));
        p.add(new JLabel("Tiền dịch vụ (đ):")); p.add(txtDV);
        p.add(new JLabel("Tiền đền bù thiết bị (đ):")); p.add(txtDenBu);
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
}
