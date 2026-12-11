package hms.model;

public class PhienDangNhap {
    private static PhienDangNhap instance;
    private TaiKhoan taiKhoanHienTai;
    private NhanVien nhanVienHienTai;

    private PhienDangNhap() {}

    public static synchronized PhienDangNhap getInstance() {
        if (instance == null) {
            instance = new PhienDangNhap();
        }
        return instance;
    }

    public void dangNhap(TaiKhoan tk, NhanVien nv) {
        this.taiKhoanHienTai = tk;
        this.nhanVienHienTai = nv;
    }

    public void dangXuat() {
        this.taiKhoanHienTai = null;
        this.nhanVienHienTai = null;
    }

    public TaiKhoan getTaiKhoanHienTai() { return taiKhoanHienTai; }
    public NhanVien getNhanVienHienTai() { return nhanVienHienTai; }
    public VaiTro getVaiTroHienTai() {
        return taiKhoanHienTai != null ? taiKhoanHienTai.getVaiTro() : null;
    }
}
