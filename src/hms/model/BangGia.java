package hms.model;

import java.time.LocalDate;

public class BangGia {
    private String maBangGia;
    private String tenBangGia;
    private LoaiBangGia loaiBangGia;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private String maLoaiPhong; // null = áp dụng tất cả
    private double heSo;

    public BangGia() {}

    public BangGia(String maBangGia, String tenBangGia, LoaiBangGia loaiBangGia,
                   LocalDate ngayBatDau, LocalDate ngayKetThuc, String maLoaiPhong, double heSo) {
        this.maBangGia = maBangGia;
        this.tenBangGia = tenBangGia;
        this.loaiBangGia = loaiBangGia;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.maLoaiPhong = maLoaiPhong;
        this.heSo = heSo;
    }

    public boolean hieuLucCho(LocalDate ngay, String maLoai) {
        boolean trongKhoang = !ngay.isBefore(ngayBatDau) && !ngay.isAfter(ngayKetThuc);
        boolean khopLoai = (maLoaiPhong == null || maLoaiPhong.isEmpty() || maLoaiPhong.equals(maLoai));
        return trongKhoang && khopLoai;
    }

    public int doUuTien() {
        switch (loaiBangGia) {
            case LE: return 3;
            case CAO_DIEM:
            case THAP_DIEM: return 2;
            case CUOI_TUAN: return 1;
            default: return 0;
        }
    }

    public String getMaBangGia() { return maBangGia; }
    public void setMaBangGia(String maBangGia) { this.maBangGia = maBangGia; }
    public String getTenBangGia() { return tenBangGia; }
    public void setTenBangGia(String tenBangGia) { this.tenBangGia = tenBangGia; }
    public LoaiBangGia getLoaiBangGia() { return loaiBangGia; }
    public void setLoaiBangGia(LoaiBangGia loaiBangGia) { this.loaiBangGia = loaiBangGia; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public String getMaLoaiPhong() { return maLoaiPhong; }
    public void setMaLoaiPhong(String maLoaiPhong) { this.maLoaiPhong = maLoaiPhong; }
    public double getHeSo() { return heSo; }
    public void setHeSo(double heSo) { this.heSo = heSo; }
}
