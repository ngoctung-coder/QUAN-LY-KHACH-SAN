package hms.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ThietBiPhong {
    private String maThietBi;
    private String soPhong;
    private NhomThietBi nhomThietBi = NhomThietBi.KHAC;
    private String tenThietBi;
    private BigDecimal giaMuaMoi = BigDecimal.ZERO;
    private LocalDate ngayMua = LocalDate.now();
    private int tuoiThoNam = 5;
    private int soLuong = 1;
    private int soLuongHuHong = 0;
    private TinhTrangThietBi tinhTrang = TinhTrangThietBi.BINH_THUONG;

    public ThietBiPhong() {}

    private static BigDecimal nonNegative(BigDecimal value) {
        return (value != null && value.compareTo(BigDecimal.ZERO) >= 0) ? value : BigDecimal.ZERO;
    }

    public ThietBiPhong(String maThietBi, String soPhong, String tenThietBi,
                        BigDecimal giaMuaMoi, LocalDate ngayMua, int tuoiThoNam,
                        TinhTrangThietBi tinhTrang) {
        this(maThietBi, soPhong, tenThietBi, giaMuaMoi, ngayMua, tuoiThoNam, 1, tinhTrang);
    }

    public ThietBiPhong(String maThietBi, String soPhong, String tenThietBi,
                        BigDecimal giaMuaMoi, LocalDate ngayMua, int tuoiThoNam,
                        int soLuong, TinhTrangThietBi tinhTrang) {
        this(maThietBi, soPhong, NhomThietBi.KHAC, tenThietBi, giaMuaMoi, ngayMua, tuoiThoNam, soLuong, tinhTrang);
    }

    public ThietBiPhong(String maThietBi, String soPhong, NhomThietBi nhomThietBi, String tenThietBi,
                        BigDecimal giaMuaMoi, LocalDate ngayMua, int tuoiThoNam,
                        int soLuong, TinhTrangThietBi tinhTrang) {
        this.maThietBi = maThietBi;
        this.soPhong = soPhong;
        this.nhomThietBi = nhomThietBi != null ? nhomThietBi : NhomThietBi.KHAC;
        this.tenThietBi = tenThietBi;
        this.giaMuaMoi = nonNegative(giaMuaMoi);
        this.ngayMua = ngayMua != null ? ngayMua : LocalDate.now();
        this.tuoiThoNam = Math.max(1, tuoiThoNam);
        this.soLuong = Math.max(1, soLuong);
        this.tinhTrang = tinhTrang != null ? tinhTrang : TinhTrangThietBi.BINH_THUONG;
        this.soLuongHuHong = (this.tinhTrang == TinhTrangThietBi.HONG || this.tinhTrang == TinhTrangThietBi.MAT) ? 1 : 0;
    }

    /**
     * BR-19: Tính giá trị còn lại theo khấu hao tuyến tính theo ngày sử dụng,
     * áp dụng mức sàn tối thiểu 10% giá mua mới (khi giaMuaMoi > 0).
     */
    public BigDecimal tinhGiaTriConLai(LocalDate ngayTinh) {
        if (giaMuaMoi == null || giaMuaMoi.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        LocalDate moc = ngayTinh != null ? ngayTinh : LocalDate.now();
        long soNgaySuDung = Math.max(0L, ChronoUnit.DAYS.between(ngayMua, moc));
        double soNamSuDung = soNgaySuDung / 365.0;
        double tyLeHaoMon = Math.min(1.0, soNamSuDung / Math.max(1, tuoiThoNam));
        BigDecimal tyLeConLai = BigDecimal.valueOf(1.0 - tyLeHaoMon);
        BigDecimal giaTriKhauHao = giaMuaMoi.multiply(tyLeConLai).setScale(0, RoundingMode.HALF_UP);
        BigDecimal giaSanToiThieu = giaMuaMoi.multiply(new BigDecimal("0.10")).setScale(0, RoundingMode.HALF_UP);
        return giaTriKhauHao.max(giaSanToiThieu);
    }

    /**
     * BR-19: Tỷ lệ % hao mòn theo ngày sử dụng và tuổi thọ (tối đa 90% do mức sàn giá trị còn lại 10%).
     */
    public double tinhPhanTramHaoMon(LocalDate ngayTinh) {
        LocalDate moc = ngayTinh != null ? ngayTinh : LocalDate.now();
        long soNgaySuDung = Math.max(0L, ChronoUnit.DAYS.between(ngayMua, moc));
        double soNamSuDung = soNgaySuDung / 365.0;
        double tyLeHaoMon = Math.min(0.90, soNamSuDung / Math.max(1, tuoiThoNam));
        return Math.round(tyLeHaoMon * 1000.0) / 10.0;
    }

    /**
     * BR-19: Tiền đền bù = giá trị còn lại * số lượng hỏng/mất nếu thiết bị Hỏng hoặc Mất; ngược lại = 0.
     */
    public BigDecimal tinhTienDenBu(LocalDate ngayTinh) {
        if (tinhTrang == TinhTrangThietBi.HONG || tinhTrang == TinhTrangThietBi.MAT) {
            int sl = soLuongHuHong > 0 ? Math.min(soLuongHuHong, Math.max(1, soLuong)) : 1;
            return tinhGiaTriConLai(ngayTinh).multiply(BigDecimal.valueOf(sl));
        }
        return BigDecimal.ZERO;
    }

    public String getMaThietBi() { return maThietBi; }
    public void setMaThietBi(String maThietBi) { this.maThietBi = maThietBi; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public NhomThietBi getNhomThietBi() { return nhomThietBi != null ? nhomThietBi : NhomThietBi.KHAC; }
    public void setNhomThietBi(NhomThietBi nhomThietBi) {
        this.nhomThietBi = nhomThietBi != null ? nhomThietBi : NhomThietBi.KHAC;
    }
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
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = Math.max(1, soLuong); }
    public int getSoLuongHuHong() { return soLuongHuHong; }
    public void setSoLuongHuHong(int soLuongHuHong) {
        this.soLuongHuHong = Math.max(0, Math.min(soLuongHuHong, Math.max(1, this.soLuong)));
    }
    public TinhTrangThietBi getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(TinhTrangThietBi tinhTrang) {
        this.tinhTrang = tinhTrang != null ? tinhTrang : TinhTrangThietBi.BINH_THUONG;
        if (this.tinhTrang == TinhTrangThietBi.BINH_THUONG) {
            this.soLuongHuHong = 0;
        } else if (this.soLuongHuHong <= 0) {
            this.soLuongHuHong = 1;
        }
    }
}
