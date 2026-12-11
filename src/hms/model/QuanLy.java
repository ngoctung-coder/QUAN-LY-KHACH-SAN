package hms.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class QuanLy extends NhanVien {
    private double mucDuyetToiDa = 50_000_000;

    public QuanLy() {}

    public QuanLy(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                  String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(maNV, hoTen, soDienThoai, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
    }

    @Override
    public VaiTro getVaiTro() { return VaiTro.QUAN_LY; }

    @Override
    public List<ChucNang> layChucNangDuocPhep() {
        return Arrays.asList(
            ChucNang.QUAN_LY_PHONG,
            ChucNang.DAT_PHONG,
            ChucNang.CHECK_IN_OUT,
            ChucNang.KIEM_TRA_PHONG,
            ChucNang.QUAN_LY_KHO,
            ChucNang.LAP_HOA_DON,
            ChucNang.XEM_BAO_CAO,
            ChucNang.QUAN_LY_NHAN_SU
        );
    }

    @Override
    public double tinhPhuCap() {
        return phuCap * 1.5;
    }

    public boolean duyet(double soTien) {
        return soTien <= mucDuyetToiDa;
    }

    public double getMucDuyetToiDa() { return mucDuyetToiDa; }
    public void setMucDuyetToiDa(double mucDuyetToiDa) { this.mucDuyetToiDa = mucDuyetToiDa; }
}
