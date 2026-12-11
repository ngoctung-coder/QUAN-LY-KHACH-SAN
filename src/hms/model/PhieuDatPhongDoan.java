package hms.model;

/**
 * Đa hình & Template Method (Mục 15, UC-09, BR-27): Phiếu đặt phòng đoàn (>= 5 phòng).
 */
public class PhieuDatPhongDoan extends PhieuDatPhong {
    private String tenDoan;
    private int soThanhVien;
    private boolean gopHoaDon = true;

    public PhieuDatPhongDoan() {}

    @Override
    public boolean laPhieuDoan() { return true; }

    @Override
    public double tinhCocToiThieu() {
        // BR-27 & UC-09: Đặt đoàn tối thiểu 20% tổng tiền phòng
        return tinhTongTienPhongDuKien() * ThamSoHeThong.getInstance().getTyLeCocToiThieu();
    }

    public String getTenDoan() { return tenDoan; }
    public void setTenDoan(String tenDoan) { this.tenDoan = tenDoan; }
    public int getSoThanhVien() { return soThanhVien; }
    public void setSoThanhVien(int soThanhVien) { this.soThanhVien = soThanhVien; }
    public boolean isGopHoaDon() { return gopHoaDon; }
    public void setGopHoaDon(boolean gopHoaDon) { this.gopHoaDon = gopHoaDon; }
}
