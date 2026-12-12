package hms.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class HoaDon {
    private String maHD;
    private String maLuuTru;
    private String maNVLap;
    private LocalDateTime ngayLap = LocalDateTime.now();
    private BigDecimal tienPhong = BigDecimal.ZERO;
    private BigDecimal tienDichVu = BigDecimal.ZERO;
    private BigDecimal tienDenBu = BigDecimal.ZERO;
    private BigDecimal phuPhi = BigDecimal.ZERO;
    private BigDecimal giamGiaHangKhach = BigDecimal.ZERO;
    private BigDecimal giamGiaKhuyenMai = BigDecimal.ZERO;
    private BigDecimal vat = BigDecimal.ZERO;
    private BigDecimal tienDaCoc = BigDecimal.ZERO;
    private BigDecimal tongThanhToan = BigDecimal.ZERO;
    private BigDecimal daThanhToan = BigDecimal.ZERO;
    private TrangThaiHoaDon trangThai = TrangThaiHoaDon.CHUA_THANH_TOAN;

    public HoaDon() {}

    private static BigDecimal nonNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static BigDecimal nonNegative(BigDecimal value) {
        return (value != null && value.compareTo(BigDecimal.ZERO) >= 0) ? value : BigDecimal.ZERO;
    }

    /**
     * BR-12: Hóa đơn = (phòng + dịch vụ + đền bù + phụ phí - giảm giá tối đa 30%) * (1 + VAT 10%) - cọc.
     */
    public void tinhTong(double tyLeGiamHang, double tyLeGiamKM) {
        BigDecimal tongTruocGiam = nonNull(tienPhong)
                .add(nonNull(tienDichVu))
                .add(nonNull(tienDenBu))
                .add(nonNull(phuPhi));

        double maxGiam = ThamSoHeThong.getInstance().getPhanTramGiamToiDa();
        double tongTyLeGiam = Math.min(maxGiam, Math.max(0.0, tyLeGiamHang) + Math.max(0.0, tyLeGiamKM));
        double tyLeHangThuc = Math.min(Math.max(0.0, tyLeGiamHang), tongTyLeGiam);
        double tyLeKMThuc = Math.max(0.0, tongTyLeGiam - tyLeHangThuc);

        this.giamGiaHangKhach = tongTruocGiam.multiply(BigDecimal.valueOf(tyLeHangThuc)).setScale(0, RoundingMode.HALF_UP);
        this.giamGiaKhuyenMai = tongTruocGiam.multiply(BigDecimal.valueOf(tyLeKMThuc)).setScale(0, RoundingMode.HALF_UP);

        BigDecimal sauGiam = tongTruocGiam.subtract(giamGiaHangKhach).subtract(giamGiaKhuyenMai);
        if (sauGiam.compareTo(BigDecimal.ZERO) < 0) {
            sauGiam = BigDecimal.ZERO;
        }
        this.vat = sauGiam.multiply(BigDecimal.valueOf(ThamSoHeThong.getInstance().getVat())).setScale(0, RoundingMode.HALF_UP);
        BigDecimal tong = sauGiam.add(vat).subtract(nonNull(tienDaCoc));
        this.tongThanhToan = tong.compareTo(BigDecimal.ZERO) > 0 ? tong : BigDecimal.ZERO;
    }

    public BigDecimal getConPhaiTra() {
        BigDecimal conLai = nonNull(tongThanhToan).subtract(nonNull(daThanhToan));
        return conLai.compareTo(BigDecimal.ZERO) > 0 ? conLai : BigDecimal.ZERO;
    }

    public void apDungDenBuThietBi(List<ThietBiPhong> danhSachThietBi, LocalDate ngayTinh) {
        BigDecimal tongDenBu = BigDecimal.ZERO;
        if (danhSachThietBi != null) {
            for (ThietBiPhong tb : danhSachThietBi) {
                if (tb != null) {
                    tongDenBu = tongDenBu.add(tb.tinhTienDenBu(ngayTinh));
                }
            }
        }
        this.tienDenBu = tongDenBu;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }
    public String getMaLuuTru() { return maLuuTru; }
    public void setMaLuuTru(String maLuuTru) { this.maLuuTru = maLuuTru; }
    public String getMaNVLap() { return maNVLap; }
    public void setMaNVLap(String maNVLap) { this.maNVLap = maNVLap; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }
    public BigDecimal getTienPhong() { return tienPhong; }
    public void setTienPhong(BigDecimal tienPhong) { this.tienPhong = nonNegative(tienPhong); }
    public void setTienPhong(double tienPhong) { this.tienPhong = nonNegative(BigDecimal.valueOf(tienPhong)); }
    public BigDecimal getTienDichVu() { return tienDichVu; }
    public void setTienDichVu(BigDecimal tienDichVu) { this.tienDichVu = nonNegative(tienDichVu); }
    public void setTienDichVu(double tienDichVu) { this.tienDichVu = nonNegative(BigDecimal.valueOf(tienDichVu)); }
    public BigDecimal getTienDenBu() { return tienDenBu; }
    public void setTienDenBu(BigDecimal tienDenBu) { this.tienDenBu = nonNegative(tienDenBu); }
    public void setTienDenBu(double tienDenBu) { this.tienDenBu = nonNegative(BigDecimal.valueOf(tienDenBu)); }
    public BigDecimal getPhuPhi() { return phuPhi; }
    public void setPhuPhi(BigDecimal phuPhi) { this.phuPhi = nonNegative(phuPhi); }
    public void setPhuPhi(double phuPhi) { this.phuPhi = nonNegative(BigDecimal.valueOf(phuPhi)); }
    public BigDecimal getGiamGiaHangKhach() { return giamGiaHangKhach; }
    public void setGiamGiaHangKhach(BigDecimal giamGiaHangKhach) { this.giamGiaHangKhach = nonNull(giamGiaHangKhach); }
    public BigDecimal getGiamGiaKhuyenMai() { return giamGiaKhuyenMai; }
    public void setGiamGiaKhuyenMai(BigDecimal giamGiaKhuyenMai) { this.giamGiaKhuyenMai = nonNull(giamGiaKhuyenMai); }
    public BigDecimal getVat() { return vat; }
    public void setVat(BigDecimal vat) { this.vat = nonNull(vat); }
    public BigDecimal getTienDaCoc() { return tienDaCoc; }
    public void setTienDaCoc(BigDecimal tienDaCoc) { this.tienDaCoc = nonNegative(tienDaCoc); }
    public void setTienDaCoc(double tienDaCoc) { this.tienDaCoc = nonNegative(BigDecimal.valueOf(tienDaCoc)); }
    public BigDecimal getTongThanhToan() { return tongThanhToan; }
    public void setTongThanhToan(BigDecimal tongThanhToan) { this.tongThanhToan = nonNull(tongThanhToan); }
    public BigDecimal getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(BigDecimal daThanhToan) { this.daThanhToan = nonNegative(daThanhToan); }
    public void setDaThanhToan(double daThanhToan) { this.daThanhToan = nonNegative(BigDecimal.valueOf(daThanhToan)); }
    public TrangThaiHoaDon getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiHoaDon trangThai) { this.trangThai = trangThai; }
}
