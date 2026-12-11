package hms.model;

import java.time.LocalDateTime;

public class LuuTru {
    private String maLuuTru;
    private String maPhieu;
    private LocalDateTime thoiGianNhanThucTe;
    private LocalDateTime thoiGianTraDuKien;
    private LocalDateTime thoiGianTraThucTe;
    private TrangThaiLuuTru trangThai = TrangThaiLuuTru.DANG_O;
    private String soTheKhoa;
    private String maNVCheckIn;

    public LuuTru() {}

    public String getMaLuuTru() { return maLuuTru; }
    public void setMaLuuTru(String maLuuTru) { this.maLuuTru = maLuuTru; }
    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }
    public LocalDateTime getThoiGianNhanThucTe() { return thoiGianNhanThucTe; }
    public void setThoiGianNhanThucTe(LocalDateTime thoiGianNhanThucTe) { this.thoiGianNhanThucTe = thoiGianNhanThucTe; }
    public LocalDateTime getThoiGianTraDuKien() { return thoiGianTraDuKien; }
    public void setThoiGianTraDuKien(LocalDateTime thoiGianTraDuKien) { this.thoiGianTraDuKien = thoiGianTraDuKien; }
    public LocalDateTime getThoiGianTraThucTe() { return thoiGianTraThucTe; }
    public void setThoiGianTraThucTe(LocalDateTime thoiGianTraThucTe) { this.thoiGianTraThucTe = thoiGianTraThucTe; }
    public TrangThaiLuuTru getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiLuuTru trangThai) { this.trangThai = trangThai; }
    public String getSoTheKhoa() { return soTheKhoa; }
    public void setSoTheKhoa(String soTheKhoa) { this.soTheKhoa = soTheKhoa; }
    public String getMaNVCheckIn() { return maNVCheckIn; }
    public void setMaNVCheckIn(String maNVCheckIn) { this.maNVCheckIn = maNVCheckIn; }
}
