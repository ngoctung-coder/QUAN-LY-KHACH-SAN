package hms.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class QuanTriVien extends NhanVien {
    private String capDoQuyen = "SUPER";

    public QuanTriVien() {}

    public QuanTriVien(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                       String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(maNV, hoTen, soDienThoai, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
    }

    @Override
    public VaiTro getVaiTro() { return VaiTro.ADMIN; }

    @Override
    public List<ChucNang> layChucNangDuocPhep() {
        return Arrays.asList(
            ChucNang.QUAN_LY_TAI_KHOAN,
            ChucNang.QUAN_LY_NHAN_SU
        );
    }

    @Override
    public double tinhPhuCap() {
        return phuCap + 1_000_000;
    }

    public String getCapDoQuyen() { return capDoQuyen; }
    public void setCapDoQuyen(String capDoQuyen) { this.capDoQuyen = capDoQuyen; }
}
