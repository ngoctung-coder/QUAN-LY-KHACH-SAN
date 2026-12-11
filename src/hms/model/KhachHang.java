package hms.model;

import java.time.LocalDate;

public class KhachHang extends Nguoi {
    private String maKH;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String passport;
    private String quocTich = "Việt Nam";
    private String diaChi;
    private HangKhach hangKhach = HangKhach.THUONG;
    private double tongChiTieu;
    private MucDanhSachDen mucDanhSachDen;
    private String lyDoDanhSachDen;

    public KhachHang() {}

    public KhachHang(String maKH, String hoTen, String soDienThoai, String cccd) {
        super(hoTen, soDienThoai, "", cccd);
        this.maKH = maKH;
    }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getPassport() { return passport; }
    public void setPassport(String passport) { this.passport = passport; }
    public String getQuocTich() { return quocTich; }
    public void setQuocTich(String quocTich) { this.quocTich = quocTich; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public HangKhach getHangKhach() { return hangKhach; }
    public void setHangKhach(HangKhach hangKhach) { this.hangKhach = hangKhach; }
    public double getTongChiTieu() { return tongChiTieu; }
    public void setTongChiTieu(double tongChiTieu) { this.tongChiTieu = tongChiTieu; }
    public MucDanhSachDen getMucDanhSachDen() { return mucDanhSachDen; }
    public void setMucDanhSachDen(MucDanhSachDen mucDanhSachDen) { this.mucDanhSachDen = mucDanhSachDen; }
    public String getLyDoDanhSachDen() { return lyDoDanhSachDen; }
    public void setLyDoDanhSachDen(String lyDoDanhSachDen) { this.lyDoDanhSachDen = lyDoDanhSachDen; }

    @Override
    public String toString() {
        return maKH + " - " + hoTen + " (" + soDienThoai + " | " + hangKhach + ")";
    }
}
