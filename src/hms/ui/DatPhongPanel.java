package hms.ui;

import hms.controller.DatPhongController;
import hms.model.*;
import hms.service.NghiepVuException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatPhongPanel extends JPanel {
    private final DatPhongController controller = new DatPhongController();
    private static final DateTimeFormatter FMT_GIO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DefaultTableModel modelPhieu = new DefaultTableModel(
        new String[]{"Mã phiếu", "Mã KH", "Tên khách hàng", "Số phòng", "Số khách (NL/TE)", "Ngày nhận (Check-in)", "Ngày trả (Check-out)", "Kênh", "Trạng thái", "Tổng dự kiến"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPhieu = new JTable(modelPhieu);
    private List<PhieuDatPhong> dsPhieu = Collections.emptyList();

    public DatPhongPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeHMS.BG_LIGHT);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(ThemeHMS.BG_LIGHT);
        JButton btnDatMoi = new JButton("Đặt phòng mới (UC-07/08/09)");
        JButton btnChiTiet = new JButton("Xem chi tiết");
        JButton btnHuy = new JButton("Hủy phiếu (UC-11)");
        JButton btnQuet = new JButton("Quét quá hạn (UC-13)");
        JButton btnIn = new JButton("In phiếu xác nhận");
        JButton btnTaiLai = new JButton("Tải lại");

        ThemeHMS.stylePrimaryButton(btnDatMoi);
        ThemeHMS.styleGoldButton(btnChiTiet);
        ThemeHMS.styleSecondaryButton(btnHuy);
        ThemeHMS.styleSecondaryButton(btnQuet);
        ThemeHMS.styleSecondaryButton(btnIn);
        ThemeHMS.styleSecondaryButton(btnTaiLai);

        btnDatMoi.addActionListener(e -> moDialogDatPhong());
        btnChiTiet.addActionListener(e -> xuLyXemChiTiet());
        btnHuy.addActionListener(e -> xuLyHuyPhieu());
        btnQuet.addActionListener(e -> {
            try {
                int n = new hms.service.QuanLyDatPhongService().quetQuaHan();
                JOptionPane.showMessageDialog(this, "Đã xử lý " + n + " phiếu quá hạn giữ phòng / quá hạn cọc.");
                taiDanhSach();
            } catch (NghiepVuException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnIn.addActionListener(e -> xuLyInPhieu());
        btnTaiLai.addActionListener(e -> taiDanhSach());

        top.add(btnDatMoi);
        top.add(btnChiTiet);
        top.add(btnHuy);
        top.add(btnQuet);
        top.add(btnIn);
        top.add(btnTaiLai);
        add(top, BorderLayout.NORTH);

        tblPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhieu.setToolTipText("Nhấp đúp vào dòng để xem chi tiết đơn đặt phòng & yêu cầu đặc biệt");
        tblPhieu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblPhieu.getSelectedRow() >= 0) {
                    xuLyXemChiTiet();
                }
            }
        });
        ThemeHMS.styleTable(tblPhieu);
        add(new JScrollPane(tblPhieu), BorderLayout.CENTER);
        taiDanhSach();
    }

    public void taiDanhSach() {
        modelPhieu.setRowCount(0);
        try {
            Map<String, String> tenKHMap = new HashMap<>();
            for (KhachHang kh : controller.timKhachHang("")) {
                tenKHMap.put(kh.getMaKH(), kh.getHoTen());
            }
            dsPhieu = controller.layDanhSachPhieu();
            for (PhieuDatPhong p : dsPhieu) {
                StringBuilder dsPhongStr = new StringBuilder();
                int tongNL = 0, tongTE = 0;
                for (ChiTietDatPhong ct : p.getChiTietList()) {
                    if (dsPhongStr.length() > 0) dsPhongStr.append(", ");
                    dsPhongStr.append(ct.getSoPhong());
                    tongNL += ct.getSoNguoiLon();
                    tongTE += ct.getSoTreEm();
                }
                String tenKH = tenKHMap.getOrDefault(p.getMaKH(), "");
                String gioNhan = p.getNgayNhan() != null ? p.getNgayNhan().atTime(ThamSoHeThong.getInstance().getGioNhanChuan()).format(FMT_GIO) : "";
                String gioTra = p.getNgayTra() != null ? p.getNgayTra().atTime(ThamSoHeThong.getInstance().getGioTraChuan()).format(FMT_GIO) : "";
                modelPhieu.addRow(new Object[]{
                    p.getMaPhieu(), p.getMaKH(), tenKH, dsPhongStr.toString(),
                    tongNL + " NL / " + tongTE + " TE",
                    gioNhan, gioTra,
                    p.getKenhDat(), p.getTrangThai(), String.format("%,.0f đ", p.tinhTongTienPhongDuKien())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Không tải được danh sách đặt phòng từ CSDL:\n" + ex.getMessage(),
                "Lỗi kết nối DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moDialogDatPhong() {
        List<KhachHang> dsKH = new ArrayList<>();
        try {
            dsKH = controller.timKhachHang("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách khách hàng: " + ex.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JCheckBox chkKhachMoi = new JCheckBox("Nhập khách hàng mới", dsKH.isEmpty());
        JComboBox<KhachHang> cbKH = new JComboBox<>(dsKH.toArray(new KhachHang[0]));
        JTextField txtHoTen = new JTextField();
        JTextField txtNgaySinh = new JTextField("1995-01-01");
        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextField txtSDT = new JTextField();
        JTextField txtCCCD = new JTextField();
        JTextField txtPassport = new JTextField();
        JTextField txtQuocTich = new JTextField("Việt Nam");
        JTextField txtEmail = new JTextField();
        JTextField txtDiaChi = new JTextField();
        JComboBox<HangKhach> cbHangKhach = new JComboBox<>(HangKhach.values());

        Runnable toggleKhach = () -> {
            boolean moi = chkKhachMoi.isSelected();
            cbKH.setEnabled(!moi);
            txtHoTen.setEnabled(moi);
            txtNgaySinh.setEnabled(moi);
            cbGioiTinh.setEnabled(moi);
            txtSDT.setEnabled(moi);
            txtCCCD.setEnabled(moi);
            txtPassport.setEnabled(moi);
            txtQuocTich.setEnabled(moi);
            txtEmail.setEnabled(moi);
            txtDiaChi.setEnabled(moi);
            cbHangKhach.setEnabled(moi);
        };
        chkKhachMoi.addActionListener(e -> toggleKhach.run());
        toggleKhach.run();

        List<Phong> tatCaPhong = new ArrayList<>();
        try {
            tatCaPhong = new hms.dao.PhongDAO().timTatCa(null);
        } catch (Exception ignored) {}
        final List<Phong> dsPhongFinal = tatCaPhong;
        final Map<String, String> loaiTheoSoPhong = new HashMap<>();
        for (Phong ph : dsPhongFinal) {
            loaiTheoSoPhong.put(ph.getSoPhong(), ph.getMaLoai());
        }

        JTextField txtSoPhong = new JTextField();
        JComboBox<String> cbMaLoai = new JComboBox<>(new String[]{"STD", "SUP", "DLX", "SUT"});
        cbMaLoai.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    setText(LoaiPhong.tenTiengViet(value.toString()));
                }
                return this;
            }
        });
        DefaultListModel<String> modelPhongTrong = new DefaultListModel<>();
        JList<String> listPhongTrong = new JList<>(modelPhongTrong);
        listPhongTrong.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listPhongTrong.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (index0 == index1) {
                    if (isSelectedIndex(index0)) {
                        removeSelectionInterval(index0, index0);
                    } else {
                        addSelectionInterval(index0, index0);
                    }
                } else {
                    super.setSelectionInterval(index0, index1);
                }
            }
        });
        listPhongTrong.setVisibleRowCount(4);

        final java.util.Set<String> phongDaChon = new java.util.LinkedHashSet<>();
        JTextField txtNguoiLon = new JTextField("2");
        JTextField txtTreEm = new JTextField("0");
        JTextField txtNgayNhan = new JTextField(LocalDate.now().toString());
        JTextField txtGioNhan = new JTextField("14:00");
        JTextField txtNgayTra = new JTextField(LocalDate.now().plusDays(2).toString());
        JComboBox<KenhDat> cbKenh = new JComboBox<>(KenhDat.values());
        JTextField txtCoc = new JTextField("0");
        JComboBox<HinhThucThanhToan> cbHinhThuc = new JComboBox<>(HinhThucThanhToan.values());
        final boolean[] dangDongBoPhong = {false};

        Runnable capNhatTienCoc = () -> {
            if (cbKenh.getSelectedItem() != KenhDat.DIEN_THOAI) {
                return;
            }
            try {
                LocalDate nhan = LocalDate.parse(txtNgayNhan.getText().trim());
                LocalDate tra = LocalDate.parse(txtNgayTra.getText().trim());
                if (!tra.isAfter(nhan)) {
                    txtCoc.setText("0");
                    return;
                }
                List<String> dsSoPhong = tachDanhSachSoPhong(txtSoPhong.getText());
                if (dsSoPhong.isEmpty()) {
                    txtCoc.setText("0");
                    return;
                }
                String maLoaiMacDinh = (String) cbMaLoai.getSelectedItem();
                Map<String, Double> giaTheoLoai = new HashMap<>();
                double tongTien = 0.0;
                for (String phongTrim : dsSoPhong) {
                    tongTien += layGiaPhongCoCache(giaTheoLoai, loaiTheoSoPhong, phongTrim, maLoaiMacDinh, nhan, tra);
                }
                double tyLeCoc = ThamSoHeThong.getInstance().getTyLeCocToiThieu();
                txtCoc.setText(String.valueOf(Math.round(tongTien * tyLeCoc)));
            } catch (Exception ignored) {}
        };

        Runnable locPhongTheoLoai = () -> {
            dangDongBoPhong[0] = true;
            try {
                modelPhongTrong.clear();
                String loai = (String) cbMaLoai.getSelectedItem();
                java.util.Set<String> phongBan = new java.util.HashSet<>();
                boolean nhanHomNay = false;
                try {
                    LocalDate dNhan = LocalDate.parse(txtNgayNhan.getText().trim());
                    LocalDate dTra = LocalDate.parse(txtNgayTra.getText().trim());
                    nhanHomNay = dNhan.equals(LocalDate.now());
                    if (dTra.isAfter(dNhan)) {
                        phongBan.addAll(new hms.dao.PhieuDatPhongDAO().timPhongBiChongLich(dNhan, dTra));
                    }
                } catch (Exception ignored) {}
                if (nhanHomNay) {
                    for (Phong ph : dsPhongFinal) {
                        if (ph.getTrangThai() == TrangThaiPhong.DANG_DON_DEP
                                || ph.getTrangThai() == TrangThaiPhong.DANG_SU_DUNG) {
                            phongBan.add(ph.getSoPhong());
                        }
                    }
                }
                for (Phong ph : dsPhongFinal) {
                    if (!ph.isNgungSuDung() && ph.getTrangThai() != TrangThaiPhong.BAO_TRI
                            && !phongBan.contains(ph.getSoPhong()) && loai.equals(ph.getMaLoai())) {
                        modelPhongTrong.addElement(ph.getSoPhong() + " (Tầng " + ph.getTang() + ")");
                    }
                }
                phongDaChon.removeAll(phongBan);
                txtSoPhong.setText(String.join(", ", phongDaChon));
                for (int i = 0; i < modelPhongTrong.size(); i++) {
                    String so = modelPhongTrong.getElementAt(i).split(" ")[0];
                    if (phongDaChon.contains(so)) {
                        listPhongTrong.addSelectionInterval(i, i);
                    }
                }
            } finally {
                dangDongBoPhong[0] = false;
            }
            capNhatTienCoc.run();
        };
        cbMaLoai.addActionListener(e -> locPhongTheoLoai.run());
        javax.swing.event.DocumentListener ngayChangeListener = new javax.swing.event.DocumentListener() {
            private void onChanged() {
                if (txtNgayNhan.getText().trim().length() == 10 && txtNgayTra.getText().trim().length() == 10) {
                    locPhongTheoLoai.run();
                }
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
        };
        txtNgayNhan.getDocument().addDocumentListener(ngayChangeListener);
        txtNgayTra.getDocument().addDocumentListener(ngayChangeListener);
        txtNgayNhan.addActionListener(e -> locPhongTheoLoai.run());
        txtNgayTra.addActionListener(e -> locPhongTheoLoai.run());
        txtSoPhong.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void onChanged() {
                if (!dangDongBoPhong[0]) {
                    capNhatTienCoc.run();
                }
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { onChanged(); }
        });
        txtSoPhong.addActionListener(e -> capNhatTienCoc.run());
        listPhongTrong.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDongBoPhong[0]) {
                for (int i = 0; i < modelPhongTrong.size(); i++) {
                    String so = modelPhongTrong.getElementAt(i).split(" ")[0];
                    if (listPhongTrong.isSelectedIndex(i)) {
                        phongDaChon.add(so);
                    } else {
                        phongDaChon.remove(so);
                    }
                }
                dangDongBoPhong[0] = true;
                try {
                    txtSoPhong.setText(String.join(", ", phongDaChon));
                } finally {
                    dangDongBoPhong[0] = false;
                }
                capNhatTienCoc.run();
            }
        });
        locPhongTheoLoai.run();
        JButton btnLocPhongTheoNgay = new JButton("Lọc phòng trống theo ngày");
        ThemeHMS.styleGoldButton(btnLocPhongTheoNgay);
        btnLocPhongTheoNgay.addActionListener(e -> locPhongTheoLoai.run());
        JCheckBox chkDoan = new JCheckBox("Đặt đoàn (>= 5 phòng)");
        JTextField txtTenDoan = new JTextField();
        JTextField txtYeuCau = new JTextField();

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 4));
        p.add(chkKhachMoi); p.add(cbKH);
        p.add(new JLabel("<html>Họ tên khách mới <font color='red'>*</font>:</html>")); p.add(txtHoTen);
        p.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); p.add(txtNgaySinh);
        p.add(new JLabel("Giới tính:")); p.add(cbGioiTinh);
        p.add(new JLabel("<html>Số điện thoại (10 số) <font color='red'>*</font>:</html>")); p.add(txtSDT);
        p.add(new JLabel("<html>CCCD (12 số) <font color='red'>*</font>:</html>")); p.add(txtCCCD);
        p.add(new JLabel("Passport (nếu có):")); p.add(txtPassport);
        p.add(new JLabel("Quốc tịch:")); p.add(txtQuocTich);
        p.add(new JLabel("Email:")); p.add(txtEmail);
        p.add(new JLabel("Địa chỉ:")); p.add(txtDiaChi);
        p.add(new JLabel("Hạng khách:")); p.add(cbHangKhach);
        p.add(new JLabel("<html>Số người lớn <font color='red'>*</font>:</html>")); p.add(txtNguoiLon);
        p.add(new JLabel("Số trẻ em:")); p.add(txtTreEm);
        p.add(new JLabel("<html>Loại phòng <font color='red'>*</font>:</html>")); p.add(cbMaLoai);
        p.add(new JLabel("<html>Chọn phòng trống theo loại <font color='red'>*</font>:</html>")); p.add(new JScrollPane(listPhongTrong));
        p.add(new JLabel("<html>Số phòng đã chọn (hoặc nhập) <font color='red'>*</font>:</html>")); p.add(txtSoPhong);
        p.add(new JLabel("<html>Ngày nhận (yyyy-MM-dd) <font color='red'>*</font>:</html>")); p.add(txtNgayNhan);
        p.add(new JLabel("Giờ nhận dự kiến (HH:mm):")); p.add(txtGioNhan);
        p.add(new JLabel("<html>Ngày trả (yyyy-MM-dd) <font color='red'>*</font>:</html>")); p.add(txtNgayTra);
        p.add(new JLabel("Kiểm tra phòng theo ngày:")); p.add(btnLocPhongTheoNgay);
        JLabel lblCoc = new JLabel("<html>Tiền cọc (20% tiền phòng) <font color='red'>*</font>:</html>");
        JLabel lblHinhThuc = new JLabel("Hình thức thanh toán cọc:");
        p.add(new JLabel("<html>Kênh đặt <font color='red'>*</font>:</html>")); p.add(cbKenh);
        p.add(lblCoc); p.add(txtCoc);
        p.add(lblHinhThuc); p.add(cbHinhThuc);
        p.add(chkDoan); p.add(txtTenDoan);
        p.add(new JLabel("Yêu cầu đặc biệt:")); p.add(txtYeuCau);

        Runnable capNhatHienThiCoc = () -> {
            boolean quaDT = cbKenh.getSelectedItem() == KenhDat.DIEN_THOAI;
            lblCoc.setVisible(quaDT);
            txtCoc.setVisible(quaDT);
            lblHinhThuc.setVisible(quaDT);
            cbHinhThuc.setVisible(quaDT);
            if (!quaDT) {
                txtCoc.setText("0");
            } else {
                capNhatTienCoc.run();
            }
            p.revalidate();
            p.repaint();
        };
        cbKenh.addActionListener(e -> capNhatHienThiCoc.run());
        capNhatHienThiCoc.run();

        JScrollPane scrollPane = new JScrollPane(p);
        scrollPane.setPreferredSize(new Dimension(580, 480));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        if (JOptionPane.showConfirmDialog(this, scrollPane, "Tạo phiếu đặt phòng", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                LocalDate nhan = LocalDate.parse(txtNgayNhan.getText().trim());
                LocalDate tra = LocalDate.parse(txtNgayTra.getText().trim());
                String maLoaiMacDinh = (String) cbMaLoai.getSelectedItem();
                Map<String, Double> giaTheoLoai = new HashMap<>();
                boolean quaDT = cbKenh.getSelectedItem() == KenhDat.DIEN_THOAI;
                double coc = quaDT ? Double.parseDouble(txtCoc.getText().trim()) : 0.0;
                if (quaDT && coc <= 0) {
                    JOptionPane.showMessageDialog(this,
                        "Đặt phòng qua điện thoại bắt buộc phải thanh toán tiền cọc (> 0)!",
                        "Thiếu tiền cọc", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                KhachHang kh;
                if (chkKhachMoi.isSelected()) {
                    kh = new KhachHang(null, txtHoTen.getText().trim(), txtSDT.getText().trim(), txtCCCD.getText().trim());
                    String nsStr = txtNgaySinh.getText().trim();
                    if (!nsStr.isEmpty()) {
                        kh.setNgaySinh(LocalDate.parse(nsStr));
                    }
                    kh.setGioiTinh((String) cbGioiTinh.getSelectedItem());
                    kh.setPassport(txtPassport.getText().trim());
                    kh.setQuocTich(txtQuocTich.getText().trim());
                    kh.setEmail(txtEmail.getText().trim());
                    kh.setDiaChi(txtDiaChi.getText().trim());
                    kh.setHangKhach((HangKhach) cbHangKhach.getSelectedItem());
                } else {
                    kh = (KhachHang) cbKH.getSelectedItem();
                }

                String nlStr = txtNguoiLon.getText().trim();
                String teStr = txtTreEm.getText().trim();
                int tongNL = nlStr.isEmpty() ? 1 : Integer.parseInt(nlStr);
                int tongTE = teStr.isEmpty() ? 0 : Integer.parseInt(teStr);
                if (tongNL < 1) {
                    JOptionPane.showMessageDialog(this, "Số người lớn phải >= 1!", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (tongTE < 0) {
                    JOptionPane.showMessageDialog(this, "Số trẻ em phải >= 0!", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                List<String> dsSoPhong = tachDanhSachSoPhong(txtSoPhong.getText());
                if (dsSoPhong.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập ít nhất 1 phòng!", "Thiếu phòng", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                List<ChiTietDatPhong> chiTiets = new ArrayList<>();
                int soPhongChon = dsSoPhong.size();
                int nlMoiPhong = tongNL / soPhongChon;
                int nlDu = tongNL % soPhongChon;
                int teMoiPhong = tongTE / soPhongChon;
                int teDu = tongTE % soPhongChon;

                for (int idx = 0; idx < soPhongChon; idx++) {
                    String phongTrim = dsSoPhong.get(idx);
                    double giaPhong = layGiaPhongCoCache(giaTheoLoai, loaiTheoSoPhong, phongTrim, maLoaiMacDinh, nhan, tra);
                    int nl = nlMoiPhong + (idx < nlDu ? 1 : 0);
                    int te = teMoiPhong + (idx < teDu ? 1 : 0);
                    chiTiets.add(new ChiTietDatPhong(null, phongTrim, giaPhong, nl, te));
                }

                String yeuCau = txtYeuCau.getText().trim();
                String gioNhanStr = txtGioNhan.getText().trim();
                if (!gioNhanStr.isEmpty() && !gioNhanStr.equals("14:00")) {
                    yeuCau = (yeuCau.isEmpty() ? "" : yeuCau + " | ") + "Giờ nhận dự kiến: " + gioNhanStr;
                }
                if (quaDT) {
                    int xacNhanCoc = JOptionPane.showConfirmDialog(
                        this,
                        String.format("Xác nhận khách đã thanh toán tiền cọc %,.0f đ (%s)?\n(Chỉ khi thanh toán cọc phòng mới chuyển sang ĐÃ ĐẶT)",
                            coc, cbHinhThuc.getSelectedItem()),
                        "Xác nhận thanh toán tiền cọc",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (xacNhanCoc != JOptionPane.YES_OPTION) {
                        JOptionPane.showMessageDialog(this, "Chưa thanh toán tiền cọc — hủy tạo phiếu đặt phòng.");
                        return;
                    }
                }
                PhieuDatPhong phieu = controller.datPhong(
                    kh, chiTiets, nhan, tra,
                    (KenhDat) cbKenh.getSelectedItem(), coc, (HinhThucThanhToan) cbHinhThuc.getSelectedItem(),
                    yeuCau, chkDoan.isSelected(), txtTenDoan.getText().trim()
                );
                if (quaDT) {
                    String htmlCoc = "<html><body style='font-family:sans-serif;padding:16px;'>" +
                        "<h2>HÓA ĐƠN THANH TOÁN TIỀN CỌC ĐẶT PHÒNG</h2>" +
                        "<p><b>Mã phiếu:</b> " + phieu.getMaPhieu() + "</p>" +
                        "<p><b>Khách hàng:</b> " + kh.getHoTen() + " (" + kh.getSoDienThoai() + ")</p>" +
                        "<p><b>Phòng đã đặt:</b> " + txtSoPhong.getText().trim() + "</p>" +
                        "<p><b>Ngày nhận:</b> " + nhan + " &rarr; <b>Ngày trả:</b> " + tra + "</p>" +
                        "<p><b>Hình thức thanh toán:</b> " + cbHinhThuc.getSelectedItem() + "</p>" +
                        "<h3>SỐ TIỀN CỌC ĐÃ THU: " + String.format("%,.0f đ", coc) + "</h3>" +
                        "<p><i>Trạng thái phòng đã chuyển sang: ĐÃ ĐẶT</i></p>" +
                        "</body></html>";
                    new PrintPreviewDialog(SwingUtilities.getWindowAncestor(this), "Hóa đơn thanh toán tiền cọc", htmlCoc).setVisible(true);
                }
                JOptionPane.showMessageDialog(this, "Đặt phòng thành công! Mã phiếu: " + phieu.getMaPhieu() + " (Phòng đã chuyển sang ĐÃ ĐẶT)");
                taiDanhSach();
            } catch (NghiepVuException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nghiệp vụ", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private List<String> tachDanhSachSoPhong(String rawSoPhong) {
        List<String> dsSoPhong = new ArrayList<>();
        if (rawSoPhong == null) return dsSoPhong;
        for (String sp : rawSoPhong.split(",")) {
            String phongTrim = sp.trim();
            if (!phongTrim.isEmpty()) {
                dsSoPhong.add(phongTrim);
            }
        }
        return dsSoPhong;
    }

    private double layGiaPhongCoCache(Map<String, Double> giaTheoLoai, Map<String, String> loaiTheoSoPhong,
                                      String soPhong, String maLoaiMacDinh,
                                      LocalDate nhan, LocalDate tra) throws NghiepVuException {
        String maLoaiPhong = loaiTheoSoPhong.get(soPhong);
        if (maLoaiPhong == null || maLoaiPhong.trim().isEmpty()) {
            maLoaiPhong = maLoaiMacDinh;
        }
        Double giaPhong = giaTheoLoai.get(maLoaiPhong);
        if (giaPhong == null) {
            giaPhong = controller.tinhGiaPhong(maLoaiPhong, nhan, tra);
            giaTheoLoai.put(maLoaiPhong, giaPhong);
        }
        return giaPhong;
    }

    private void xuLyHuyPhieu() {
        int row = tblPhieu.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu để hủy.");
            return;
        }
        String lyDo = JOptionPane.showInputDialog(this, "Nhập lý do hủy (tối thiểu 5 ký tự):");
        if (lyDo == null) return;
        try {
            controller.huyPhieu(dsPhieu.get(row), lyDo);
            JOptionPane.showMessageDialog(this, "Đã hủy phiếu thành công.");
            taiDanhSach();
        } catch (NghiepVuException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyInPhieu() {
        int row = tblPhieu.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một phiếu để xem trước & in.");
            return;
        }
        PhieuDatPhong p = dsPhieu.get(row);
        String tenKH = String.valueOf(modelPhieu.getValueAt(row, 2));
        String gioNhan = p.getNgayNhan() != null ? p.getNgayNhan().atTime(ThamSoHeThong.getInstance().getGioNhanChuan()).format(FMT_GIO) : "";
        String gioTra = p.getNgayTra() != null ? p.getNgayTra().atTime(ThamSoHeThong.getInstance().getGioTraChuan()).format(FMT_GIO) : "";
        String yeuCauStr = (p.getYeuCauDacBiet() != null && !p.getYeuCauDacBiet().trim().isEmpty())
            ? p.getYeuCauDacBiet().trim() : "Không có";
        String html = "<html><body style='font-family:sans-serif;padding:16px;'>" +
            "<h2>PHIẾU XÁC NHẬN ĐẶT PHÒNG</h2>" +
            "<p><b>Mã phiếu:</b> " + p.getMaPhieu() + "</p>" +
            "<p><b>Khách hàng:</b> " + p.getMaKH() + " - " + tenKH + "</p>" +
            "<p><b>Ngày nhận:</b> " + gioNhan + " &rarr; <b>Ngày trả:</b> " + gioTra + "</p>" +
            "<p><b>Kênh đặt:</b> " + p.getKenhDat() + " | <b>Trạng thái:</b> " + p.getTrangThai() + "</p>" +
            "<p><b>Yêu cầu đặc biệt:</b> " + yeuCauStr + "</p>" +
            "<p><b>Tổng tiền phòng dự kiến:</b> " + String.format("%,.0f đ", p.tinhTongTienPhongDuKien()) + "</p>" +
            "</body></html>";
        new PrintPreviewDialog(SwingUtilities.getWindowAncestor(this), "In phiếu đặt phòng", html).setVisible(true);
    }

    private void xuLyXemChiTiet() {
        int row = tblPhieu.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu đặt phòng để xem chi tiết.");
            return;
        }
        PhieuDatPhong p = dsPhieu.get(row);
        KhachHang kh = null;
        double daCoc = 0;
        try {
            kh = new hms.dao.KhachHangDAO().timTheoMa(p.getMaKH());
            daCoc = new hms.dao.PhieuDatPhongDAO().tongTienDaCoc(p.getMaPhieu());
        } catch (Exception ignored) {}

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(ThemeHMS.BG_LIGHT);
        root.setPreferredSize(new Dimension(560, 460));

        JPanel info = new JPanel(new GridLayout(0, 2, 8, 6));
        ThemeHMS.styleCard(info);
        info.add(new JLabel("Mã phiếu:")); info.add(new JLabel(p.getMaPhieu()));
        info.add(new JLabel("Trạng thái:")); info.add(new JLabel(String.valueOf(p.getTrangThai())));
        info.add(new JLabel("Khách hàng:")); info.add(new JLabel(kh != null ? (kh.getMaKH() + " - " + kh.getHoTen()) : p.getMaKH()));
        info.add(new JLabel("SĐT / CCCD:")); info.add(new JLabel(kh != null ? (kh.getSoDienThoai() + " / " + kh.getCccd()) : "-"));
        info.add(new JLabel("Hạng khách:")); info.add(new JLabel(kh != null && kh.getHangKhach() != null ? kh.getHangKhach().name() : "THUONG"));
        info.add(new JLabel("Kênh đặt:")); info.add(new JLabel(String.valueOf(p.getKenhDat())));
        info.add(new JLabel("Ngày nhận -> Ngày trả:")); info.add(new JLabel(p.getNgayNhan() + "  ->  " + p.getNgayTra() + " (" + p.tinhSoDem() + " đêm)"));
        info.add(new JLabel("Tổng tiền phòng dự kiến:")); info.add(new JLabel(String.format("%,.0f đ", p.tinhTongTienPhongDuKien())));
        info.add(new JLabel("Tiền đã cọc:")); info.add(new JLabel(String.format("%,.0f đ", daCoc)));
        if (p instanceof PhieuDatPhongDoan) {
            String tenDoan = ((PhieuDatPhongDoan) p).getTenDoan();
            if (tenDoan != null && !tenDoan.trim().isEmpty()) {
                info.add(new JLabel("Tên đoàn:")); info.add(new JLabel(tenDoan));
            }
        }
        root.add(info, BorderLayout.NORTH);

        DefaultTableModel modelCT = new DefaultTableModel(new String[]{"Số phòng", "Người lớn", "Trẻ em", "Giá áp dụng"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (ChiTietDatPhong ct : p.getChiTietList()) {
            modelCT.addRow(new Object[]{
                ct.getSoPhong(), ct.getSoNguoiLon(), ct.getSoTreEm(),
                String.format("%,.0f đ", ct.getGiaApDung())
            });
        }
        JTable tblCT = new JTable(modelCT);
        ThemeHMS.styleTable(tblCT);
        JScrollPane spCT = new JScrollPane(tblCT);
        spCT.setBorder(BorderFactory.createTitledBorder("Danh sách phòng đã đặt"));
        root.add(spCT, BorderLayout.CENTER);

        String yeuCau = (p.getYeuCauDacBiet() != null && !p.getYeuCauDacBiet().trim().isEmpty())
            ? p.getYeuCauDacBiet().trim() : "Không có yêu cầu đặc biệt.";
        JTextArea txtYC = new JTextArea(yeuCau, 3, 40);
        txtYC.setEditable(false);
        txtYC.setLineWrap(true);
        txtYC.setWrapStyleWord(true);
        txtYC.setFont(ThemeHMS.FONT_REGULAR);
        txtYC.setBackground(ThemeHMS.BG_WHITE);
        txtYC.setForeground(ThemeHMS.TEXT_DARK);
        txtYC.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane spYC = new JScrollPane(txtYC);
        spYC.setBorder(BorderFactory.createTitledBorder("Yêu cầu đặc biệt"));
        root.add(spYC, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, root, "Chi tiết đơn đặt phòng — " + p.getMaPhieu(), JOptionPane.PLAIN_MESSAGE);
    }
}
