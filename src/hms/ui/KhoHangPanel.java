package hms.ui;

import hms.dao.KhoHangDAO;
import hms.model.VatTuKho;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Màn hình Quản lý Kho hàng (Nhóm 6: UC-31 đến UC-36, BR-15).
 */
public class KhoHangPanel extends JPanel {
    private static final DateTimeFormatter FMT_GIO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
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

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(ThemeHMS.BG_LIGHT);

        JPanel rowTacVu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rowTacVu.setBackground(ThemeHMS.BG_LIGHT);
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

        rowTacVu.add(btnNhap);
        rowTacVu.add(btnXuat);
        rowTacVu.add(btnThem);
        rowTacVu.add(btnSua);
        rowTacVu.add(btnXoa);
        rowTacVu.add(btnKiemKe);

        JPanel rowChungTu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rowChungTu.setBackground(ThemeHMS.BG_LIGHT);
        JButton btnHoaDonNhap = new JButton("Hóa đơn nhập hàng");
        JButton btnVatTuPhong = new JButton("Vật tư từ buồng phòng");
        ThemeHMS.styleSuccessButton(btnHoaDonNhap);
        ThemeHMS.styleSecondaryButton(btnVatTuPhong);
        btnHoaDonNhap.addActionListener(e -> moDialogHoaDonNhapHang());
        btnVatTuPhong.addActionListener(e -> moDialogVatTuBuongPhong());
        rowChungTu.add(btnHoaDonNhap);
        rowChungTu.add(btnVatTuPhong);

        top.add(rowTacVu);
        top.add(rowChungTu);
        add(top, BorderLayout.NORTH);

        ThemeHMS.styleTable(tblKho);
        tblKho.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblKho), BorderLayout.CENTER);

        taiDuLieuTuCSDL();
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
                khoDAO.nhapKhoKemChiPhi(ma, ten, sl, donGia);
                taiDuLieuTuCSDL();
                double thanhTien = sl * donGia;
                String thoiGian = LocalDateTime.now().format(FMT_GIO);
                String html = taoHtmlHoaDonNhapHang(null, ma, ten, donVi, sl, donGia, thanhTien, thoiGian);
                new PrintPreviewDialog(SwingUtilities.getWindowAncestor(this), "Hóa đơn nhập hàng", html).setVisible(true);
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

    private void moDialogHoaDonNhapHang() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Hóa đơn nhập hàng", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(860, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(8, 8));

        DefaultTableModel modelLS = new DefaultTableModel(
                new String[]{"Mã phiếu", "Mã hàng", "Tên hàng hóa", "Số lượng", "Đơn giá", "Thành tiền", "Thời gian lập"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tblLS = new JTable(modelLS);
        ThemeHMS.styleTable(tblLS);
        tblLS.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel lblTong = new JLabel("Tổng tiền nhập: 0 đ");
        lblTong.setFont(ThemeHMS.FONT_TITLE);
        lblTong.setForeground(ThemeHMS.NAVY_DARK);

        final List<Object[]> dsNhap = new java.util.ArrayList<>();
        final Map<String, String> donViTheoMa = new HashMap<>();

        Runnable taiLichSu = () -> {
            modelLS.setRowCount(0);
            dsNhap.clear();
            donViTheoMa.clear();
            double tongTien = 0;
            try {
                for (VatTuKho vt : khoDAO.layTatCa()) {
                    donViTheoMa.put(vt.getMaHang(), vt.getDonVi());
                }
                for (Object[] r : khoDAO.layLichSuNhapKho()) {
                    dsNhap.add(r);
                    double donGia = r[4] instanceof Number ? ((Number) r[4]).doubleValue() : 0;
                    double thanhTien = r[5] instanceof Number ? ((Number) r[5]).doubleValue() : 0;
                    tongTien += thanhTien;
                    modelLS.addRow(new Object[]{
                            r[0],
                            r[1],
                            r[2],
                            r[3],
                            String.format("%,.0f đ", donGia),
                            String.format("%,.0f đ", thanhTien),
                            dinhDangThoiGian(r[6])
                    });
                }
                lblTong.setText(String.format("Tổng tiền nhập: %,.0f đ (%d hóa đơn)", tongTien, dsNhap.size()));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi tải lịch sử nhập kho: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        };

        Runnable inPhieuDangChon = () -> {
            int row = tblLS.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng chọn một hóa đơn nhập hàng để in.");
                return;
            }
            Object[] r = dsNhap.get(row);
            Integer id = r[0] instanceof Number ? ((Number) r[0]).intValue() : null;
            String maHang = r[1] != null ? String.valueOf(r[1]) : "";
            String tenHang = r[2] != null ? String.valueOf(r[2]) : "";
            int sl = r[3] instanceof Number ? ((Number) r[3]).intValue() : 0;
            double donGia = r[4] instanceof Number ? ((Number) r[4]).doubleValue() : 0;
            double thanhTien = r[5] instanceof Number ? ((Number) r[5]).doubleValue() : 0;
            String thoiGian = dinhDangThoiGian(r[6]);
            String donVi = donViTheoMa.getOrDefault(maHang, "");
            String html = taoHtmlHoaDonNhapHang(id, maHang, tenHang, donVi, sl, donGia, thanhTien, thoiGian);
            new PrintPreviewDialog(dlg, "Hóa đơn nhập hàng", html).setVisible(true);
        };

        tblLS.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tblLS.getSelectedRow() >= 0) {
                    inPhieuDangChon.run();
                }
            }
        });

        JButton btnIn = new JButton("In nhanh phiếu nhập");
        JButton btnTaiLai = new JButton("Làm mới");
        JButton btnDong = new JButton("Đóng");
        ThemeHMS.stylePrimaryButton(btnIn);
        ThemeHMS.styleSecondaryButton(btnTaiLai);
        ThemeHMS.styleSecondaryButton(btnDong);

        btnIn.addActionListener(e -> inPhieuDangChon.run());
        btnTaiLai.addActionListener(e -> taiLichSu.run());
        btnDong.addActionListener(e -> dlg.dispose());

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        footer.add(lblTong, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(btnIn);
        actions.add(btnTaiLai);
        actions.add(btnDong);
        footer.add(actions, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tblLS);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        dlg.add(scroll, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);

        taiLichSu.run();
        dlg.setVisible(true);
    }

    private void moDialogVatTuBuongPhong() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Vật tư từ buồng phòng", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(960, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(8, 8));

        DefaultTableModel modelSD = new DefaultTableModel(
                new String[]{"ID", "Mã lưu trú", "Số phòng", "Mã hàng", "Tên hàng hóa", "Số lượng", "Đơn giá", "Thành tiền", "Nguồn", "Thời gian"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tblSD = new JTable(modelSD);
        ThemeHMS.styleTable(tblSD);
        tblSD.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel lblTong = new JLabel("Tổng lượt xuất: 0");
        lblTong.setFont(ThemeHMS.FONT_BOLD);
        lblTong.setForeground(ThemeHMS.NAVY_DARK);

        Runnable taiLichSu = () -> {
            modelSD.setRowCount(0);
            int tongSL = 0;
            double tongTienGoiThem = 0;
            int soDong = 0;
            try {
                for (Object[] r : khoDAO.layLichSuSuDungVatTu()) {
                    soDong++;
                    int sl = r[5] instanceof Number ? ((Number) r[5]).intValue() : 0;
                    double donGia = r[6] instanceof Number ? ((Number) r[6]).doubleValue() : 0;
                    double thanhTien = r[7] instanceof Number ? ((Number) r[7]).doubleValue() : 0;
                    String nguon = r[8] != null ? String.valueOf(r[8]) : "";
                    tongSL += sl;
                    if ("GOI_THEM".equalsIgnoreCase(nguon)) {
                        tongTienGoiThem += thanhTien;
                    }
                    modelSD.addRow(new Object[]{
                            r[0],
                            r[1] != null ? r[1] : "",
                            r[2] != null ? r[2] : "",
                            r[3] != null ? r[3] : "",
                            r[4] != null ? r[4] : "",
                            sl,
                            String.format("%,.0f đ", donGia),
                            String.format("%,.0f đ", thanhTien),
                            nguon,
                            dinhDangThoiGian(r[9])
                    });
                }
                lblTong.setText(String.format("Tổng lượt: %d | Tổng số lượng: %d | Tổng tiền gọi thêm: %,.0f đ",
                        soDong, tongSL, tongTienGoiThem));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi tải lịch sử vật tư buồng phòng: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        };

        JButton btnTaiLai = new JButton("Làm mới");
        JButton btnDong = new JButton("Đóng");
        ThemeHMS.styleSecondaryButton(btnTaiLai);
        ThemeHMS.styleSecondaryButton(btnDong);
        btnTaiLai.addActionListener(e -> taiLichSu.run());
        btnDong.addActionListener(e -> dlg.dispose());

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        footer.add(lblTong, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(btnTaiLai);
        actions.add(btnDong);
        footer.add(actions, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tblSD);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        dlg.add(scroll, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);

        taiLichSu.run();
        dlg.setVisible(true);
    }

    private String taoHtmlHoaDonNhapHang(Integer idPhieu, String maHang, String tenHang, String donVi,
                                         int soLuong, double donGia, double thanhTien, String thoiGianLap) {
        String dvDisplay = (donVi != null && !donVi.trim().isEmpty()) ? donVi.trim() : "-";
        String soPhieuHtml = idPhieu != null
                ? "<p><b>Số phiếu nhập:</b> #" + idPhieu + "</p>"
                : "";
        return "<html><body style='font-family:sans-serif;padding:16px;'>"
                + "<h2 style='color:#1B263B;margin-bottom:4px;'>HÓA ĐƠN NHẬP HÀNG</h2>"
                + "<p style='color:#475569;margin-top:0;'>Khách sạn HMS — Chứng từ nhập kho vật tư</p>"
                + "<hr/>"
                + soPhieuHtml
                + "<p><b>Thời gian lập:</b> " + escapeHtml(thoiGianLap) + "</p>"
                + "<table border='1' cellpadding='6' cellspacing='0' width='100%' style='border-collapse:collapse;margin-top:10px;'>"
                + "<tr style='background-color:#1B263B;color:#FFFFFF;'>"
                + "<th align='left'>Mã hàng</th>"
                + "<th align='left'>Tên hàng</th>"
                + "<th align='center'>Đơn vị</th>"
                + "<th align='right'>Số lượng</th>"
                + "<th align='right'>Đơn giá</th>"
                + "<th align='right'>Thành tiền</th>"
                + "</tr>"
                + "<tr>"
                + "<td>" + escapeHtml(maHang) + "</td>"
                + "<td>" + escapeHtml(tenHang) + "</td>"
                + "<td align='center'>" + escapeHtml(dvDisplay) + "</td>"
                + "<td align='right'>" + soLuong + "</td>"
                + "<td align='right'>" + String.format("%,.0f đ", donGia) + "</td>"
                + "<td align='right'><b>" + String.format("%,.0f đ", thanhTien) + "</b></td>"
                + "</tr>"
                + "</table>"
                + "<h3 style='text-align:right;margin-top:14px;'>TỔNG THÀNH TIỀN: " + String.format("%,.0f đ", thanhTien) + "</h3>"
                + "<p><i>Chi phí nhập hàng đã được ghi nhận trừ vào báo cáo doanh thu thuần.</i></p>"
                + "</body></html>";
    }

    private String dinhDangThoiGian(Object ts) {
        if (ts == null) {
            return "";
        }
        if (ts instanceof Timestamp) {
            return ((Timestamp) ts).toLocalDateTime().format(FMT_GIO);
        }
        if (ts instanceof LocalDateTime) {
            return ((LocalDateTime) ts).format(FMT_GIO);
        }
        return String.valueOf(ts);
    }

    private String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
