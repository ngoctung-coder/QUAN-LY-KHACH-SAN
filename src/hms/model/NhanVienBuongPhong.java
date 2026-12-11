package hms.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class NhanVienBuongPhong extends NhanVien {
    private int dinhMucPhongMoiCa = 12;

    public NhanVienBuongPhong() {}

    public NhanVienBuongPhong(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                               String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(maNV, hoTen, soDienThoai, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
    }

    @Override
    public VaiTro getVaiTro() { return VaiTro.BUONG_PHONG; }

    @Override
    public List<ChucNang> layChucNangDuocPhep() {
        return Arrays.asList(
            ChucNang.QUAN_LY_PHONG,
            ChucNang.KIEM_TRA_PHONG
        );
    }

    @Override
    public double tinhPhuCap() {
        return phuCap + 300_000;
    }

    public int getDinhMucPhongMoiCa() { return dinhMucPhongMoiCa; }
    public void setDinhMucPhongMoiCa(int dinhMucPhongMoiCa) { this.dinhMucPhongMoiCa = dinhMucPhongMoiCa; }
}
