package hms.controller;

import hms.model.TaiKhoan;
import hms.model.VaiTro;
import hms.service.AuthService;
import hms.service.NghiepVuException;

public class AuthController {
    private final AuthService authService = new AuthService();

    public TaiKhoan xuLyDangNhap(String user, String pass) throws NghiepVuException {
        return authService.dangNhap(user, pass);
    }

    public void xuLyDangNhapNhanhDev(VaiTro vaiTro) {
        authService.dangNhapNhanhDev(vaiTro);
    }

    public void xuLyDangXuat() {
        authService.dangXuat();
    }
}
