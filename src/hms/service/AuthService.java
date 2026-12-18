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
        String maNV;
        switch (vaiTro) {
            case ADMIN:         maNV = "NV01"; break;
            case QUAN_LY:       maNV = "NV02"; break;
            case LE_TAN:        maNV = "NV03"; break;
            case BUONG_PHONG:   maNV = "NV04"; break;
            case NHAN_VIEN_KHO: maNV = "NV05"; break;
            default:            maNV = "NV03"; break;
        }
        NhanVien nv = NhanVienFactory.taoNhanVien(vaiTro, maNV, vaiTro.getTen());
        TaiKhoan tk = new TaiKhoan(vaiTro.name().toLowerCase(), maNV, "", vaiTro, false, 0);
        tk.setNhanVien(nv);
        PhienDangNhap.getInstance().dangNhap(tk, nv);
    }

    public void dangXuat() {
        PhienDangNhap.getInstance().dangXuat();
    }

    /**
     * BR-19: Xác thực tài khoản Quản lý/Admin duyệt miễn hoặc giảm tiền đền bù
     * mà không làm mất phiên đăng nhập của nhân viên đang đứng quầy.
     */
    public VaiTro xacThucQuanLy(String tenDangNhap, String matKhauTho) throws NghiepVuException {
        if (tenDangNhap == null || tenDangNhap.trim().isEmpty() || matKhauTho == null || matKhauTho.isEmpty()) {
            throw new NghiepVuException("Vui lòng nhập tên đăng nhập và mật khẩu Quản lý.");
        }
        try {
            TaiKhoan tk = taiKhoanDAO.timTheoTenDangNhap(tenDangNhap.trim());
            if (tk == null || tk.isBiKhoa()) {
                throw new NghiepVuException("Tài khoản Quản lý không tồn tại hoặc đang bị khóa.");
            }
            if (tk.getVaiTro() != VaiTro.QUAN_LY && tk.getVaiTro() != VaiTro.ADMIN) {
                throw new NghiepVuException("Tài khoản này không có quyền Quản lý/Admin để duyệt miễn/giảm.");
            }
            if (!tk.dangNhap(matKhauTho)) {
                throw new NghiepVuException("Mật khẩu Quản lý không chính xác.");
            }
            return tk.getVaiTro();
        } catch (SQLException e) {
            throw new NghiepVuException("Lỗi xác thực Quản lý: " + e.getMessage());
        }
    }
}
