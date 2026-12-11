package hms.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class NhanVienKho extends NhanVien {
    private String khoPhuTrach = "Kho chính";

    public NhanVienKho() {}

    public NhanVienKho(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                       String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(maNV, hoTen, soDienThoai, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
    }

    @Override
    public VaiTro getVaiTro() { return VaiTro.NHAN_VIEN_KHO; }

    @Override
    public List<ChucNang> layChucNangDuocPhep() {
        return Collections.singletonList(ChucNang.QUAN_LY_KHO);
    }

    @Override
    public double tinhPhuCap() {
        return phuCap + 300_000;
    }

    public String getKhoPhuTrach() { return khoPhuTrach; }
    public void setKhoPhuTrach(String khoPhuTrach) { this.khoPhuTrach = khoPhuTrach; }
}
