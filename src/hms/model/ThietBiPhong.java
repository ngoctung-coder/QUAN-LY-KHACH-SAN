package hms.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ThietBiPhong {
    private String maThietBi;
    private String soPhong;
    private String tenThietBi;
    private BigDecimal giaMuaMoi = BigDecimal.ZERO;
    private LocalDate ngayMua = LocalDate.now();
    private int tuoiThoNam = 5;
    private TinhTrangThietBi tinhTrang = TinhTrangThietBi.BINH_THUONG;

    public ThietBiPhong() {}

    private static BigDecimal nonNegative(BigDecimal value) {
        return (value != null && value.compareTo(BigDecimal.ZERO) >= 0) ? value : BigDecimal.ZERO;
    }

    public ThietBiPhong(String maThietBi, String soPhong, String tenThietBi,
                        BigDecimal giaMuaMoi, LocalDate ngayMua, int tuoiThoNam,
                        TinhTrangThietBi tinhTrang) {
        this.maThietBi = maThietBi;
        this.soPhong = soPhong;
        this.tenThietBi = tenThietBi;
        this.giaMuaMoi = nonNegative(giaMuaMoi);
        this.ngayMua = ngayMua != null ? ngayMua : LocalDate.now();
        this.tuoiThoNam = Math.max(1, tuoiThoNam);
        this.tinhTrang = tinhTrang != null ? tinhTrang : TinhTrangThietBi.BINH_THUONG;
    }

    /**
     * Tính giá trị còn lại theo khấu hao đường thẳng dựa trên tuổi thọ thiết bị.
     */
    public BigDecimal tinhGiaTriConLai(LocalDate ngayTinh) {
        if (giaMuaMoi == null || giaMuaMoi.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        LocalDate moc = ngayTinh != null ? ngayTinh : LocalDate.now();
        // Số năm sử dụng thực tế = số ngày từ ngày mua đến ngày tính / 365
        long soNgaySuDung = Math.max(0L, ChronoUnit.DAYS.between(ngayMua, moc));
        double soNamSuDung = soNgaySuDung / 365.0;
        // Tỷ lệ hao mòn tối đa là 1.0 (100% giá trị)
        double tyLeHaoMon = Math.min(1.0, soNamSuDung / Math.max(1, tuoiThoNam));
        // Giá trị còn lại = giá mua mới * (1 - tỷ lệ hao mòn)
        BigDecimal tyLeConLai = BigDecimal.valueOf(1.0 - tyLeHaoMon);
        BigDecimal giaTri = giaMuaMoi.multiply(tyLeConLai).setScale(0, RoundingMode.HALF_UP);
        return giaTri.compareTo(BigDecimal.ZERO) > 0 ? giaTri : BigDecimal.ZERO;
    }

    /**
     * Tiền đền bù = giá trị còn lại nếu thiết bị Hỏng hoặc Mất; ngược lại = 0.
     */
    public BigDecimal tinhTienDenBu(LocalDate ngayTinh) {
        if (tinhTrang == TinhTrangThietBi.HONG || tinhTrang == TinhTrangThietBi.MAT) {
            return tinhGiaTriConLai(ngayTinh);
        }
        return BigDecimal.ZERO;
    }

    public String getMaThietBi() { return maThietBi; }
    public void setMaThietBi(String maThietBi) { this.maThietBi = maThietBi; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public String getTenThietBi() { return tenThietBi; }
    public void setTenThietBi(String tenThietBi) { this.tenThietBi = tenThietBi; }
    public BigDecimal getGiaMuaMoi() { return giaMuaMoi; }
    public void setGiaMuaMoi(BigDecimal giaMuaMoi) {
        this.giaMuaMoi = nonNegative(giaMuaMoi);
    }
    public LocalDate getNgayMua() { return ngayMua; }
    public void setNgayMua(LocalDate ngayMua) {
        this.ngayMua = ngayMua != null ? ngayMua : LocalDate.now();
    }
    public int getTuoiThoNam() { return tuoiThoNam; }
    public void setTuoiThoNam(int tuoiThoNam) { this.tuoiThoNam = Math.max(1, tuoiThoNam); }
    public TinhTrangThietBi getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(TinhTrangThietBi tinhTrang) {
        this.tinhTrang = tinhTrang != null ? tinhTrang : TinhTrangThietBi.BINH_THUONG;
    }
}
