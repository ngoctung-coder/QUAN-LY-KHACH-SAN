package hms.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PhieuDatPhong {
    protected String maPhieu;
    protected String maKH;
    protected String maNVLap;
    protected LocalDateTime ngayLap = LocalDateTime.now();
    protected LocalDate ngayNhan;
    protected LocalDate ngayTra;
    protected KenhDat kenhDat;
    protected TrangThaiDatPhong trangThai;
    protected LocalDateTime hanGiuPhong;
    protected String yeuCauDacBiet;
    protected List<ChiTietDatPhong> chiTietList = new ArrayList<>();

    public PhieuDatPhong() {}

    public long tinhSoDem() {
        if (ngayNhan == null || ngayTra == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(ngayNhan, ngayTra));
    }

    public double tinhTongTienPhongDuKien() {
        double tong = 0;
        for (ChiTietDatPhong ct : chiTietList) {
            tong += ct.getGiaApDung();
        }
        return tong;
    }

    /**
     * BR-06: Cọc tối thiểu 20% tiền phòng dự kiến; bằng 0 nếu nhận trong ngày.
     */
    public double tinhCocToiThieu() {
        if (ngayNhan != null && ngayNhan.equals(LocalDate.now())) {
            return 0.0;
        }
        return tinhTongTienPhongDuKien() * ThamSoHeThong.getInstance().getTyLeCocToiThieu();
    }

    public boolean laPhieuDoan() { return false; }

    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }
    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    public String getMaNVLap() { return maNVLap; }
    public void setMaNVLap(String maNVLap) { this.maNVLap = maNVLap; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDateTime ngayLap) { this.ngayLap = ngayLap; }
    public LocalDate getNgayNhan() { return ngayNhan; }
    public void setNgayNhan(LocalDate ngayNhan) { this.ngayNhan = ngayNhan; }
    public LocalDate getNgayTra() { return ngayTra; }
    public void setNgayTra(LocalDate ngayTra) { this.ngayTra = ngayTra; }
    public KenhDat getKenhDat() { return kenhDat; }
    public void setKenhDat(KenhDat kenhDat) { this.kenhDat = kenhDat; }
    public TrangThaiDatPhong getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiDatPhong trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getHanGiuPhong() { return hanGiuPhong; }
    public void setHanGiuPhong(LocalDateTime hanGiuPhong) { this.hanGiuPhong = hanGiuPhong; }
    public String getYeuCauDacBiet() { return yeuCauDacBiet; }
    public void setYeuCauDacBiet(String yeuCauDacBiet) { this.yeuCauDacBiet = yeuCauDacBiet; }
    public List<ChiTietDatPhong> getChiTietList() { return chiTietList; }
    public void setChiTietList(List<ChiTietDatPhong> chiTietList) { this.chiTietList = chiTietList; }
}
