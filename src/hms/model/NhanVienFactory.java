package hms.model;

import java.time.LocalDate;

public class NhanVienFactory {
    private NhanVienFactory() {}

    public static NhanVien taoNhanVien(VaiTro vaiTro, String maNV, String hoTen) {
        return taoNhanVien(vaiTro, maNV, hoTen, "0900000000", "", "", "Chung", 8_000_000, 0, LocalDate.now(), true);
    }

    public static NhanVien taoNhanVien(VaiTro vaiTro, String maNV, String hoTen, String sdt, String email,
                                       String cccd, String boPhan, double luongCoBan, double phuCap,
                                       LocalDate ngayVaoLam, boolean dangLamViec) {
        switch (vaiTro) {
            case ADMIN:
                return new QuanTriVien(maNV, hoTen, sdt, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
            case QUAN_LY:
                return new QuanLy(maNV, hoTen, sdt, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
            case LE_TAN:
                return new LeTan(maNV, hoTen, sdt, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
            case BUONG_PHONG:
                return new NhanVienBuongPhong(maNV, hoTen, sdt, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
            case NHAN_VIEN_KHO:
                return new NhanVienKho(maNV, hoTen, sdt, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
            default:
                throw new IllegalArgumentException("Vai trò không hợp lệ: " + vaiTro);
        }
    }
}
