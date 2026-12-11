package hms.service;

import hms.dao.TaiKhoanDAO;
import hms.model.*;
import java.sql.SQLException;

public class AuthService {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public TaiKhoan dangNhap(String tenDangNhap, String matKhauTho) throws NghiepVuException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty() || matKhauTho == null || matKhauTho.isEmpty()) {
            throw new NghiepVuException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        try {
            TaiKhoan tk = taiKhoanDAO.timTheoTenDangNhap(tenDangNhap.trim());
            if (tk == null) {
                throw new NghiepVuException("Tên đăng nhập không tồn tại.");
            }
            if (tk.isBiKhoa()) {
                throw new NghiepVuException("Tài khoản đã bị khóa do nhập sai quá 5 lần (BR-16). Liên hệ Admin.");
            }
            boolean ok = tk.dangNhap(matKhauTho);
            taiKhoanDAO.capNhatTrangThaiKhoa(tk);
            if (!ok) {
                if (tk.isBiKhoa()) {
                    throw new NghiepVuException("Sai mật khẩu quá 5 lần! Tài khoản đã bị khóa.");
                }
                throw new NghiepVuException("Sai mật khẩu (lần " + tk.getSoLanSaiLienTiep() + "/5).");
            }
            PhienDangNhap.getInstance().dangNhap(tk, tk.getNhanVien());
            return tk;
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi kết nối CSDL khi đăng nhập: " + e.getMessage());
        }
    }

    public void dangNhapNhanhDev(VaiTro vaiTro) {
        String maNV = "DEV_" + vaiTro.name();
        NhanVien nv = NhanVienFactory.taoNhanVien(vaiTro, maNV, "Dev " + vaiTro.name());
        TaiKhoan tk = new TaiKhoan(vaiTro.name().toLowerCase(), maNV, "", vaiTro, false, 0);
        tk.setNhanVien(nv);
        PhienDangNhap.getInstance().dangNhap(tk, nv);
    }

    public void dangXuat() {
        PhienDangNhap.getInstance().dangXuat();
    }
}
