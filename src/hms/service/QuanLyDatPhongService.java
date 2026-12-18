package hms.service;

import hms.dao.*;
import hms.model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class QuanLyDatPhongService {
    private final PhieuDatPhongDAO phieuDAO = new PhieuDatPhongDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final BangGiaDAO bangGiaDAO = new BangGiaDAO();
    private final PhongDAO phongDAO = new PhongDAO();

    /**
     * BR-03: Kiểm tra hai khoảng nửa mở [nhanA, traA) và [nhanB, traB) có giao nhau không.
     */
    public static boolean biChongLich(LocalDate nhanA, LocalDate traA, LocalDate nhanB, LocalDate traB) {
        return nhanA.isBefore(traB) && nhanB.isBefore(traA);
    }

    /**
     * BR-04: Ngày trả sau ngày nhận; số đêm >= 1; ngày nhận không ở quá khứ.
     */
    public void kiemTraKhoangNgay(LocalDate ngayNhan, LocalDate ngayTra) throws NghiepVuException {
        if (ngayNhan == null || ngayTra == null) {
            throw new NghiepVuException("Ngày nhận và ngày trả không được để trống.");
        }
        if (ngayNhan.isBefore(LocalDate.now())) {
            throw new NghiepVuException("Ngày nhận không được ở quá khứ (BR-04).");
        }
        if (!ngayTra.isAfter(ngayNhan)) {
            throw new NghiepVuException("Ngày trả phải sau ngày nhận ít nhất 1 đêm (BR-04).");
        }
    }

    /**
     * BR-14: Kiểm tra định dạng SĐT, tuổi >= 18, danh sách đen.
     */
    public void kiemTraKhachHang(KhachHang kh) throws NghiepVuException {
        if (kh == null || kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            throw new NghiepVuException("Họ tên khách hàng không được rỗng (BR-14).");
        }
        if (kh.getSoDienThoai() == null || !kh.getSoDienThoai().matches("^0\\d{9}$")) {
            throw new NghiepVuException("Số điện thoại phải gồm 10 chữ số bắt đầu bằng 0 (BR-14).");
        }
        if (kh.getNgaySinh() != null && ChronoUnit.YEARS.between(kh.getNgaySinh(), LocalDate.now()) < 18) {
            throw new NghiepVuException("Khách hàng phải từ 18 tuổi trở lên (BR-14).");
        }
        if (kh.getMucDanhSachDen() == MucDanhSachDen.CAM_DAT) {
            throw new NghiepVuException("Khách thuộc danh sách đen mức CAM_DAT: " + kh.getLyDoDanhSachDen());
        }
    }

    public double tinhGiaPhong(String maLoai, LocalDate ngayNhan, LocalDate ngayTra) throws NghiepVuException {
        try {
            LoaiPhong lp = bangGiaDAO.timLoaiPhong(maLoai);
            if (lp == null) throw new NghiepVuException("Không tìm thấy loại phòng: " + maLoai);
            List<BangGia> dsBangGia = bangGiaDAO.layTatCa();
            ChinhSachGia chinhSach = new GiaTheoMua(dsBangGia);
            return chinhSach.tinhTongTien(lp, ngayNhan, ngayTra);
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi tính giá phòng: " + e.getMessage());
        }
    }

    public PhieuDatPhong taoPhieuDatPhong(KhachHang kh, List<ChiTietDatPhong> chiTiets,
                                           LocalDate ngayNhan, LocalDate ngayTra,
                                           KenhDat kenhDat, double tienCoc, HinhThucThanhToan hinhThucCoc,
                                           String yeuCauDacBiet, boolean laPhieuDoan, String tenDoan) throws NghiepVuException {
        kiemTraKhoangNgay(ngayNhan, ngayTra);
        kiemTraKhachHang(kh);
        if (chiTiets == null || chiTiets.isEmpty()) {
            throw new NghiepVuException("Phiếu đặt phải có ít nhất 1 phòng (BR-02).");
        }
        if (laPhieuDoan && chiTiets.size() < 5) {
            throw new NghiepVuException("Phiếu đặt đoàn phải từ 5 phòng trở lên (BR-27).");
        }

        try {
            if (kh.getMaKH() == null || kh.getMaKH().trim().isEmpty()) {
                kh.setMaKH("KH" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                khachHangDAO.themMoi(kh);
            }
            List<String> phongBan = phieuDAO.timPhongBiChongLich(ngayNhan, ngayTra);
            for (ChiTietDatPhong ct : chiTiets) {
                if (phongBan.contains(ct.getSoPhong())) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " đã bị chồng lịch (BR-03).");
                }
                Phong phong = phongDAO.timTheoSo(ct.getSoPhong());
                if (phong == null) {
                    throw new NghiepVuException("Không tìm thấy phòng " + ct.getSoPhong() + ".");
                }
                if (phong.isNgungSuDung() || phong.getTrangThai() == TrangThaiPhong.BAO_TRI) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " đang bảo trì hoặc ngừng sử dụng.");
                }
                if (ngayNhan.equals(LocalDate.now()) && phong.getTrangThai() != TrangThaiPhong.TRONG) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " đang ở trạng thái " + phong.getTrangThai().getTen() + ", phải chuyển về Trống mới có thể đặt nhận hôm nay!");
                }
                if (ct.getSoNguoiLon() < 1) {
                    throw new NghiepVuException("Mỗi phòng phải có ít nhất 1 người lớn (BR-05).");
                }
                if (ct.getSoTreEm() < 0) {
                    throw new NghiepVuException("Số trẻ em không được âm.");
                }
                LoaiPhong lp = bangGiaDAO.timLoaiPhong(phong.getMaLoai());
                if (lp != null && (ct.getSoNguoiLon() + ct.getSoTreEm()) > lp.getSucChua()) {
                    throw new NghiepVuException("Phòng " + ct.getSoPhong() + " (" + lp.getTen() + ") chỉ có sức chứa tối đa " + lp.getSucChua() + " người (BR-05)!");
                }
            }

            PhieuDatPhong phieu = laPhieuDoan ? new PhieuDatPhongDoan() : new PhieuDatPhong();
            String maPhieu = "DP" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            phieu.setMaPhieu(maPhieu);
            phieu.setMaKH(kh.getMaKH());
            NhanVien nv = PhienDangNhap.getInstance().getNhanVienHienTai();
            String maNVLap = (nv != null && nv.getMaNV() != null && !nv.getMaNV().trim().isEmpty() && !nv.getMaNV().startsWith("DEV_"))
                    ? nv.getMaNV() : "NV03";
            phieu.setMaNVLap(maNVLap);
            phieu.setNgayNhan(ngayNhan);
            phieu.setNgayTra(ngayTra);
            phieu.setKenhDat(kenhDat);
            phieu.setYeuCauDacBiet(yeuCauDacBiet);
            for (ChiTietDatPhong ct : chiTiets) {
                ct.setMaPhieu(maPhieu);
                phieu.getChiTietList().add(ct);
            }
            if (laPhieuDoan && phieu instanceof PhieuDatPhongDoan) {
                ((PhieuDatPhongDoan) phieu).setTenDoan(tenDoan);
            }

            if (kenhDat == KenhDat.DIEN_THOAI) {
                if (tienCoc <= 0) {
                    throw new NghiepVuException("Đặt phòng qua điện thoại bắt buộc phải thanh toán tiền cọc (> 0) trước khi xác nhận.");
                }
                phieu.setTrangThai(TrangThaiDatPhong.DA_XAC_NHAN);
            } else {
                tienCoc = 0;
                phieu.setTrangThai(TrangThaiDatPhong.DA_XAC_NHAN);
            }

            DatCoc coc = null;
            if (tienCoc > 0) {
                coc = new DatCoc();
                coc.setMaCoc("DC" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                coc.setMaPhieu(maPhieu);
                coc.setSoTien(tienCoc);
                coc.setHinhThuc(hinhThucCoc != null ? hinhThucCoc : HinhThucThanhToan.TIEN_MAT);
                coc.setTrangThai(TrangThaiCoc.DA_NHAN);
                coc.setMaNVThucHien(phieu.getMaNVLap());
            }

            phieuDAO.luuPhieuMoi(phieu, coc);
            if (phieu.getTrangThai() == TrangThaiDatPhong.DA_XAC_NHAN && !ngayNhan.isAfter(LocalDate.now())) {
                VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
                if (vt == null) vt = VaiTro.LE_TAN;
                for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                    phongDAO.capNhatTrangThai(ct.getSoPhong(), TrangThaiPhong.TRONG, TrangThaiPhong.DA_DAT, vt, "Đặt phòng " + phieu.getMaPhieu());
                    PhongEventBus.getInstance().phatSuKien(ct.getSoPhong());
                }
            }
            return phieu;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi lưu phiếu đặt phòng: " + e.getMessage());
        }
    }

    /**
     * BR-10: >= 3 ngày hoàn 100%, 1-<3 ngày hoàn 50%, < 24h mất cọc.
     */
    public double tinhTienHoanCocKhiHuy(PhieuDatPhong phieu, double tongCocDaNhan, boolean doKhachSanHuy) {
        if (doKhachSanHuy) return tongCocDaNhan;
        long soGioTruocNhan = ChronoUnit.HOURS.between(LocalDateTime.now(), phieu.getNgayNhan().atTime(14, 0));
        if (soGioTruocNhan >= 72) return tongCocDaNhan;
        if (soGioTruocNhan >= 24) return tongCocDaNhan * 0.5;
        return 0.0;
    }

    public void huyPhieu(PhieuDatPhong phieu, String lyDo) throws NghiepVuException {
        if (lyDo == null || lyDo.trim().length() < 5) {
            throw new NghiepVuException("Lý do hủy phải tối thiểu 5 ký tự (UC-11).");
        }
        if (phieu.getTrangThai() != TrangThaiDatPhong.DANG_XU_LY && phieu.getTrangThai() != TrangThaiDatPhong.DA_XAC_NHAN) {
            throw new NghiepVuException("Chỉ hủy được phiếu ở trạng thái DANG_XU_LY hoặc DA_XAC_NHAN (BR-08).");
        }
        try {
            phieuDAO.capNhatTrangThai(phieu.getMaPhieu(), TrangThaiDatPhong.DA_HUY);
            if (phieu.getNgayNhan() != null && !phieu.getNgayNhan().isAfter(LocalDate.now())) {
                VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
                if (vt == null) vt = VaiTro.LE_TAN;
                for (ChiTietDatPhong ct : phieu.getChiTietList()) {
                    phongDAO.capNhatTrangThai(ct.getSoPhong(), TrangThaiPhong.DA_DAT, TrangThaiPhong.TRONG, vt, "Hủy phiếu " + phieu.getMaPhieu());
                    PhongEventBus.getInstance().phatSuKien(ct.getSoPhong());
                }
            }
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi hủy phiếu: " + e.getMessage());
        }
    }

    /**
     * UC-13 & BR-10: Quét phiếu quá hạn cọc (DANG_XU_LY -> DA_HUY) và quá giờ giữ phòng (DA_XAC_NHAN -> KHONG_DEN).
     */
    public int quetQuaHan() throws NghiepVuException {
        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        VaiTro vt = PhienDangNhap.getInstance().getVaiTroHienTai();
        if (vt == null) vt = VaiTro.LE_TAN;
        try {
            for (PhieuDatPhong p : phieuDAO.layTatCa()) {
                if (p.getTrangThai() == TrangThaiDatPhong.DANG_XU_LY && p.getHanGiuPhong() != null && now.isAfter(p.getHanGiuPhong())) {
                    phieuDAO.capNhatTrangThai(p.getMaPhieu(), TrangThaiDatPhong.DA_HUY);
                    count++;
                } else if (p.getTrangThai() == TrangThaiDatPhong.DA_XAC_NHAN
                        && now.isAfter(p.getNgayNhan().atTime(ThamSoHeThong.getInstance().getGioGiuPhong()))) {
                    phieuDAO.capNhatTrangThai(p.getMaPhieu(), TrangThaiDatPhong.KHONG_DEN);
                    if (p.getNgayNhan() != null && !p.getNgayNhan().isAfter(LocalDate.now())) {
                        for (ChiTietDatPhong ct : p.getChiTietList()) {
                            phongDAO.capNhatTrangThai(ct.getSoPhong(), TrangThaiPhong.DA_DAT, TrangThaiPhong.TRONG, vt, "Khách không đến " + p.getMaPhieu());
                            PhongEventBus.getInstance().phatSuKien(ct.getSoPhong());
                        }
                    }
                    count++;
                }
            }
            return count;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi quét quá hạn: " + e.getMessage());
        }
    }
}
