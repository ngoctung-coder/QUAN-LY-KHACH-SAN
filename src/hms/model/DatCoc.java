package hms.model;

import java.time.LocalDateTime;

public class DatCoc {
    private String maCoc;
    private String maPhieu;
    private double soTien;
    private HinhThucThanhToan hinhThuc;
    private TrangThaiCoc trangThai;
    private LocalDateTime thoiGian = LocalDateTime.now();
    private String maNVThucHien;
    private String ghiChu;

    public DatCoc() {}

    public String getMaCoc() { return maCoc; }
    public void setMaCoc(String maCoc) { this.maCoc = maCoc; }
    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }
    public double getSoTien() { return soTien; }
    public void setSoTien(double soTien) { this.soTien = soTien; }
    public HinhThucThanhToan getHinhThuc() { return hinhThuc; }
    public void setHinhThuc(HinhThucThanhToan hinhThuc) { this.hinhThuc = hinhThuc; }
    public TrangThaiCoc getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiCoc trangThai) { this.trangThai = trangThai; }
    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
    public String getMaNVThucHien() { return maNVThucHien; }
    public void setMaNVThucHien(String maNVThucHien) { this.maNVThucHien = maNVThucHien; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
