package hms.model;

import java.time.LocalDate;
import java.util.List;

public abstract class NhanVien extends Nguoi {
    protected String maNV;
    protected String boPhan;
    protected double luongCoBan;
    protected double phuCap;
    protected LocalDate ngayVaoLam;
    protected boolean dangLamViec = true;

    public NhanVien() {}

    public NhanVien(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                    String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(hoTen, soDienThoai, email, cccd);
        this.maNV = maNV;
        this.boPhan = boPhan;
        this.luongCoBan = luongCoBan;
        this.phuCap = phuCap;
        this.ngayVaoLam = ngayVaoLam;
        this.dangLamViec = dangLamViec;
    }

    public abstract VaiTro getVaiTro();
    public abstract List<ChucNang> layChucNangDuocPhep();
    public abstract double tinhPhuCap();

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }
    public String getBoPhan() { return boPhan; }
    public void setBoPhan(String boPhan) { this.boPhan = boPhan; }
    public double getLuongCoBan() { return luongCoBan; }
    public void setLuongCoBan(double luongCoBan) { this.luongCoBan = luongCoBan; }
    public double getPhuCap() { return phuCap; }
    public void setPhuCap(double phuCap) { this.phuCap = phuCap; }
    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate ngayVaoLam) { this.ngayVaoLam = ngayVaoLam; }
    public boolean isDangLamViec() { return dangLamViec; }
    public void setDangLamViec(boolean dangLamViec) { this.dangLamViec = dangLamViec; }

    @Override
    public String toString() {
        return maNV + " - " + hoTen + " (" + getVaiTro() + ")";
    }
}
