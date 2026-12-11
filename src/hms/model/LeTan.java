package hms.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class LeTan extends NhanVien {
    private String ngoaiNgu = "Tiếng Anh";
    private double phuCapNgoaiNgu = 500000;
    private int soPhieuXuLyTrongCa = 0;

    public LeTan() {}

    public LeTan(String maNV, String hoTen, String soDienThoai, String email, String cccd,
                 String boPhan, double luongCoBan, double phuCap, LocalDate ngayVaoLam, boolean dangLamViec) {
        super(maNV, hoTen, soDienThoai, email, cccd, boPhan, luongCoBan, phuCap, ngayVaoLam, dangLamViec);
    }

    @Override
    public VaiTro getVaiTro() { return VaiTro.LE_TAN; }

    @Override
    public List<ChucNang> layChucNangDuocPhep() {
        return Arrays.asList(
            ChucNang.QUAN_LY_PHONG,
            ChucNang.DAT_PHONG,
            ChucNang.CHECK_IN_OUT,
            ChucNang.KIEM_TRA_PHONG,
            ChucNang.LAP_HOA_DON,
            ChucNang.XEM_BAO_CAO
        );
    }

    @Override
    public double tinhPhuCap() {
        return phuCap + phuCapNgoaiNgu;
    }

    public String getNgoaiNgu() { return ngoaiNgu; }
    public void setNgoaiNgu(String ngoaiNgu) { this.ngoaiNgu = ngoaiNgu; }
    public double getPhuCapNgoaiNgu() { return phuCapNgoaiNgu; }
    public void setPhuCapNgoaiNgu(double phuCapNgoaiNgu) { this.phuCapNgoaiNgu = phuCapNgoaiNgu; }
    public int getSoPhieuXuLyTrongCa() { return soPhieuXuLyTrongCa; }
    public void tangSoPhieuXuLy() { this.soPhieuXuLyTrongCa++; }
}
