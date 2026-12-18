package hms.service;

import hms.dao.*;
import hms.model.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class QuanLyLuuTruService {
    private final LuuTruDAO luuTruDAO = new LuuTruDAO();
    private final PhieuDatPhongDAO phieuDAO = new PhieuDatPhongDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final PhongDAO phongDAO = new PhongDAO();

    private String layMaNVHopLe() {
        NhanVien nv = PhienDangNhap.getInstance().getNhanVienHienTai();
        String ma = (nv != null) ? nv.getMaNV() : null;
        if (ma == null || ma.trim().isEmpty() || ma.startsWith("DEV_")) {
            VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
            if (vt == VaiTro.ADMIN) return "NV01";
            if (vt == VaiTro.QUAN_LY) return "NV02";
            if (vt == VaiTro.BUONG_PHONG) return "NV04";
            if (vt == VaiTro.NHAN_VIEN_KHO) return "NV05";
            return "NV03";
        }
        return ma;
    }

    public LuuTru checkIn(PhieuDatPhong phieu, List<KhachOCung> khachOCungs, String soTheKhoa) throws NghiepVuException {
        if (phieu == null || phieu.getTrangThai() != TrangThaiDatPhong.DA_XAC_NHAN) {
            throw new NghiepVuException("Chỉ check-in phiếu ở trạng thái DA_XAC_NHAN (BR-08).");
        }
        if (phieu.getNgayNhan() != null && java.time.LocalDate.now().isBefore(phieu.getNgayNhan())) {
            throw new NghiepVuException("Chưa đến ngày nhận phòng (" + phieu.getNgayNhan() + "), không thể Check-in trước ngày thuê!");
        }
        if (phieu.getNgayTra() != null && !java.time.LocalDate.now().isBefore(phieu.getNgayTra())) {
            throw new NghiepVuException("Phiếu đặt phòng đã quá ngày trả (" + phieu.getNgayTra() + "), không thể Check-in!");
        }
        try {
            for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                Phong pHienTai = phongDAO.timTheoSo(ct.getSoPhong());
                if (pHienTai == null) {
                    throw new NghiepVuException("Không tìm thấy phòng " + ct.getSoPhong() + ".");
                }
                if (pHienTai.isNgungSuDung()
                        || pHienTai.getTrangThai() == TrangThaiPhong.DANG_SU_DUNG
                        || pHienTai.getTrangThai() == TrangThaiPhong.DANG_DON_DEP
                        || pHienTai.getTrangThai() == TrangThaiPhong.BAO_TRI) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " đang ở trạng thái "
                            + (pHienTai.isNgungSuDung() ? "ngừng sử dụng" : pHienTai.getTrangThai().getTen())
                            + ", chưa sẵn sàng để Check-in!");
                }
            }
            LuuTru lt = new LuuTru();
            lt.setMaLuuTru("LT" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            lt.setMaPhieu(phieu.getMaPhieu());
            lt.setThoiGianNhanThucTe(LocalDateTime.now());
            lt.setThoiGianTraDuKien(phieu.getNgayTra().atTime(ThamSoHeThong.getInstance().getGioTraChuan()));
            lt.setTrangThai(TrangThaiLuuTru.DANG_O);
            lt.setSoTheKhoa(soTheKhoa);
            lt.setMaNVCheckIn(layMaNVHopLe());

            luuTruDAO.taoLuuTru(lt, khachOCungs);
            phieuDAO.capNhatTrangThai(phieu.getMaPhieu(), TrangThaiDatPhong.DA_NHAN_PHONG);

            VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
            if (vt == null) vt = VaiTro.LE_TAN;
            for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                Phong pHienTai = phongDAO.timTheoSo(ct.getSoPhong());
                TrangThaiPhong ttCu = (pHienTai != null) ? pHienTai.getTrangThai() : TrangThaiPhong.DA_DAT;
                phongDAO.capNhatTrangThai(ct.getSoPhong(), ttCu, TrangThaiPhong.DANG_SU_DUNG, vt, "Check-in " + lt.getMaLuuTru());
                PhongEventBus.getInstance().phatSuKien(ct.getSoPhong());
            }
            return lt;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi khi Check-in: " + e.getMessage());
        }
    }

    /**
     * Lập và thanh toán full tiền phòng ngay khi Check-in (đã trừ tiền cọc nếu có).
     */
    public HoaDon lapHoaDonTienPhongCheckIn(LuuTru lt, PhieuDatPhong phieu, KhachHang kh, HinhThucThanhToan hinhThuc) throws NghiepVuException {
        try {
            double tienPhong = phieu.tinhTongTienPhongDuKien();
            double cocDaNhan = phieuDAO.tongTienDaCoc(phieu.getMaPhieu());
            double tyLeHang = (kh != null && kh.getHangKhach() != null) ? kh.getHangKhach().getTyLeGiam() : 0.0;

            HoaDon hd = new HoaDon();
            hd.setMaHD("HDP" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
            hd.setMaLuuTru(lt.getMaLuuTru());
            hd.setMaNVLap(layMaNVHopLe());
            hd.setTienPhong(tienPhong);
            hd.setTienDichVu(0);
            hd.setTienDenBu(0);
            hd.setPhuPhi(0);
            hd.setTienDaCoc(cocDaNhan);
            hd.tinhTong(tyLeHang, 0.0);

            hd.setDaThanhToan(hd.getTongThanhToan());
            hd.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
            hoaDonDAO.luuHoaDon(hd);
            double tongTT = hd.getTongThanhToan().doubleValue();
            if (tongTT > 0) {
                hoaDonDAO.ghiThanhToan(hd.getMaHD(), tongTT, hinhThuc != null ? hinhThuc : HinhThucThanhToan.TIEN_MAT,
                        hd.getMaNVLap(), TrangThaiHoaDon.DA_THANH_TOAN, tongTT);
            }
            return hd;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi lập hóa đơn tiền phòng khi Check-in: " + e.getMessage());
        }
    }

    /**
     * BR-11: Trả muộn 1-3 giờ phụ thu 30% giá 1 đêm; trên 3 giờ tính thêm 1 đêm.
     */
    public static double tinhPhuThuTraMuon(LocalDateTime gioTraDuKien, LocalDateTime gioTraThucTe, double giaMotDem) {
        if (!gioTraThucTe.isAfter(gioTraDuKien)) return 0;
        long phutMuon = ChronoUnit.MINUTES.between(gioTraDuKien, gioTraThucTe);
        if (phutMuon <= 60) return 0;
        if (phutMuon <= 180) return giaMotDem * 0.30;
        return giaMotDem;
    }

    public HoaDon checkOut(LuuTru lt, PhieuDatPhong phieu, KhachHang kh,
                           double tienDichVu, double tienDenBu, double phuPhiKhac,
                           double tyLeGiamKM, double soTienThanhToan, HinhThucThanhToan hinhThuc) throws NghiepVuException {
        if (lt == null || lt.getTrangThai() != TrangThaiLuuTru.DANG_O) {
            throw new NghiepVuException("Hồ sơ lưu trú không ở trạng thái DANG_O.");
        }
        try {
            double tienPhong = phieu.tinhTongTienPhongDuKien();
            double giaMotDem = phieu.tinhSoDem() > 0 ? tienPhong / phieu.tinhSoDem() : tienPhong;
            LocalDateTime gioTraThucTe = LocalDateTime.now();
            double phuThuMuon = tinhPhuThuTraMuon(lt.getThoiGianTraDuKien(), gioTraThucTe, giaMotDem);
            double cocDaNhan = phieuDAO.tongTienDaCoc(phieu.getMaPhieu());

            HoaDon hd = new HoaDon();
            hd.setMaHD("HDDV" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
            hd.setMaLuuTru(lt.getMaLuuTru());
            hd.setMaNVLap(layMaNVHopLe());
            // Tiền phòng đã thu full khi Check-in; Check-out chỉ thu dịch vụ, đền bù và phụ phí trả muộn
            hd.setTienPhong(0);
            hd.setTienDichVu(tienDichVu);

            if (tienDenBu < 0) {
                java.math.BigDecimal denBuTuDong = java.math.BigDecimal.ZERO;
                ThietBiService thietBiService = new ThietBiService();
                if (phieu.getChiTietList() != null) {
                    for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                        denBuTuDong = denBuTuDong.add(thietBiService.tinhTongDenBuTuDB(ct.getSoPhong(), java.time.LocalDate.now()));
                    }
                }
                hd.setTienDenBu(denBuTuDong.doubleValue());
            } else {
                hd.setTienDenBu(tienDenBu);
            }
            hd.setPhuPhi(phuPhiKhac + phuThuMuon);
            hd.setTienDaCoc(0);

            double tyLeHang = (kh != null && kh.getHangKhach() != null) ? kh.getHangKhach().getTyLeGiam() : 0.0;
            hd.tinhTong(tyLeHang, tyLeGiamKM);

            if (hd.getTongThanhToan().compareTo(java.math.BigDecimal.ZERO) == 0) {
                hd.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
            }

            hoaDonDAO.luuHoaDon(hd);

            if (soTienThanhToan > 0) {
                java.math.BigDecimal soTienTraBD = java.math.BigDecimal.valueOf(soTienThanhToan);
                java.math.BigDecimal tongDaTra = hd.getTongThanhToan().min(soTienTraBD);
                TrangThaiHoaDon ttHD = (tongDaTra.compareTo(hd.getTongThanhToan()) >= 0) ? TrangThaiHoaDon.DA_THANH_TOAN : TrangThaiHoaDon.MOT_PHAN;
                hd.setDaThanhToan(tongDaTra);
                hd.setTrangThai(ttHD);
                hoaDonDAO.ghiThanhToan(hd.getMaHD(), soTienThanhToan, hinhThuc, hd.getMaNVLap(), ttHD, tongDaTra.doubleValue());
            }

            if (hd.getTrangThai() == TrangThaiHoaDon.DA_THANH_TOAN) {
                lt.setThoiGianTraThucTe(gioTraThucTe);
                lt.setTrangThai(TrangThaiLuuTru.DA_TRA_PHONG);
                luuTruDAO.capNhatCheckOut(lt);
                phieuDAO.capNhatTrangThai(phieu.getMaPhieu(), TrangThaiDatPhong.DA_HOAN_THANH);
                if (kh != null) {
                    kh.setHangKhach(new KhachHangDAO().capNhatHangTheoTongChiTieu(kh.getMaKH()));
                }
                VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
                if (vt == null) vt = VaiTro.LE_TAN;
                for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                    phongDAO.capNhatTrangThai(ct.getSoPhong(), TrangThaiPhong.DANG_SU_DUNG, TrangThaiPhong.DANG_DON_DEP, vt, "Check-out " + hd.getMaHD());
                    PhongEventBus.getInstance().phatSuKien(ct.getSoPhong());
                }
            }
            return hd;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi khi Check-out: " + e.getMessage());
        }
    }

    /**
     * UC-15 & BR-13: Đổi phòng khi đang lưu trú.
     */
    public void doiPhong(LuuTru lt, String phongCu, String phongMoi, String lyDo) throws NghiepVuException {
        if (lt == null || lt.getTrangThai() != TrangThaiLuuTru.DANG_O) {
            throw new NghiepVuException("Hồ sơ lưu trú không ở trạng thái DANG_O.");
        }
        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new NghiepVuException("Vui lòng nhập lý do đổi phòng (UC-15).");
        }
        Phong pMoi = phongDAO.timTheoSo(phongMoi);
        if (pMoi == null || pMoi.isNgungSuDung() || pMoi.getTrangThai() != TrangThaiPhong.TRONG) {
            throw new NghiepVuException("Phòng mới " + phongMoi + " không khả dụng hoặc không ở trạng thái TRONG.");
        }
        VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
        if (vt == null) vt = VaiTro.LE_TAN;
        String maNV = layMaNVHopLe();
        try {
            PhieuDatPhong phieu = null;
            for (PhieuDatPhong item : phieuDAO.layTatCa()) {
                if (item.getMaPhieu().equals(lt.getMaPhieu())) {
                    phieu = item;
                    break;
                }
            }
            if (phieu == null) {
                throw new NghiepVuException("Không tìm thấy phiếu đặt phòng gốc " + lt.getMaPhieu() + ".");
            }
            boolean thuocPhieu = false;
            for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                if (ct.getSoPhong().equals(phongCu)) {
                    thuocPhieu = true;
                    break;
                }
            }
            if (!thuocPhieu) {
                throw new NghiepVuException("Phòng cũ " + phongCu + " không thuộc phiếu đặt phòng " + phieu.getMaPhieu() + ".");
            }
            if (phieu.getNgayTra() != null && java.time.LocalDate.now().isBefore(phieu.getNgayTra())) {
                List<String> phongBan = phieuDAO.timPhongBiChongLich(java.time.LocalDate.now(), phieu.getNgayTra());
                if (phongBan.contains(phongMoi)) {
                    throw new NghiepVuException("Phòng mới " + phongMoi + " đã có lịch đặt trong khoảng lưu trú còn lại (BR-03).");
                }
            }
            luuTruDAO.capNhatDoiPhong(lt.getMaLuuTru(), lt.getMaPhieu(), phongCu, phongMoi, lyDo, maNV);
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi lưu đổi phòng vào CSDL: " + e.getMessage());
        }
        phongDAO.capNhatTrangThai(phongCu, TrangThaiPhong.DANG_SU_DUNG, TrangThaiPhong.DANG_DON_DEP, vt, "Đổi sang " + phongMoi + ": " + lyDo);
        phongDAO.capNhatTrangThai(phongMoi, TrangThaiPhong.TRONG, TrangThaiPhong.DANG_SU_DUNG, vt, "Đổi từ " + phongCu + ": " + lyDo);
        PhongEventBus.getInstance().phatSuKien(phongCu);
        PhongEventBus.getInstance().phatSuKien(phongMoi);
    }

    /**
     * UC-16 & BR-03: Gia hạn lưu trú.
     */
    public void giaHan(LuuTru lt, PhieuDatPhong phieu, java.time.LocalDate ngayTraMoi) throws NghiepVuException {
        if (ngayTraMoi == null || !ngayTraMoi.isAfter(phieu.getNgayTra())) {
            throw new NghiepVuException("Ngày trả mới phải sau ngày trả hiện tại (" + phieu.getNgayTra() + ").");
        }
        try {
            List<String> phongBan = phieuDAO.timPhongBiChongLich(phieu.getNgayTra(), ngayTraMoi);
            for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                if (phongBan.contains(ct.getSoPhong())) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " đã có khách đặt trong khoảng gia hạn (BR-03).");
                }
            }
            LocalDateTime thoiGianTraMoi = ngayTraMoi.atTime(ThamSoHeThong.getInstance().getGioTraChuan());
            try (java.sql.Connection c = DBConnection.getConnection()) {
                c.setAutoCommit(false);
                try {
                    try (java.sql.PreparedStatement psLT = c.prepareStatement(
                            "UPDATE luu_tru SET thoi_gian_tra_du_kien = ? WHERE ma_luu_tru = ?")) {
                        psLT.setTimestamp(1, java.sql.Timestamp.valueOf(thoiGianTraMoi));
                        psLT.setString(2, lt.getMaLuuTru());
                        psLT.executeUpdate();
                    }
                    try (java.sql.PreparedStatement psP = c.prepareStatement(
                            "UPDATE phieu_dat_phong SET ngay_tra = ? WHERE ma_phieu = ?")) {
                        psP.setDate(1, java.sql.Date.valueOf(ngayTraMoi));
                        psP.setString(2, phieu.getMaPhieu());
                        psP.executeUpdate();
                    }
                    c.commit();
                } catch (SQLException ex) {
                    c.rollback();
                    throw ex;
                }
            }
            lt.setThoiGianTraDuKien(thoiGianTraMoi);
            phieu.setNgayTra(ngayTraMoi);
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi gia hạn: " + e.getMessage());
        }
    }
}
