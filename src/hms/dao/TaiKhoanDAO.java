package hms.dao;

import hms.model.*;
import java.sql.*;

public class TaiKhoanDAO {
    public TaiKhoan timTheoTenDangNhap(String tenDangNhap) throws SQLException {
        String sql = "SELECT tk.*, nv.ho_ten, nv.so_dien_thoai, nv.email, nv.cccd, nv.bo_phan, " +
                     "nv.luong_co_ban, nv.phu_cap, nv.ngay_vao_lam, nv.dang_lam_viec " +
                     "FROM tai_khoan tk JOIN nhan_vien nv ON tk.ma_nv = nv.ma_nv " +
                     "WHERE tk.ten_dang_nhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                VaiTro vt = VaiTro.valueOf(rs.getString("vai_tro"));
                TaiKhoan tk = new TaiKhoan(
                    rs.getString("ten_dang_nhap"),
                    rs.getString("ma_nv"),
                    rs.getString("mat_khau_bam"),
                    vt,
                    rs.getBoolean("bi_khoa"),
                    rs.getInt("so_lan_sai_lien_tiep")
                );
                NhanVien nv = NhanVienFactory.taoNhanVien(
                    vt,
                    rs.getString("ma_nv"),
                    rs.getString("ho_ten"),
                    rs.getString("so_dien_thoai"),
                    rs.getString("email"),
                    rs.getString("cccd"),
                    rs.getString("bo_phan"),
                    rs.getDouble("luong_co_ban"),
                    rs.getDouble("phu_cap"),
                    rs.getDate("ngay_vao_lam").toLocalDate(),
                    rs.getBoolean("dang_lam_viec")
                );
                tk.setNhanVien(nv);
                return tk;
            }
        }
    }

    public void capNhatTrangThaiKhoa(TaiKhoan tk) throws SQLException {
        String sql = "UPDATE tai_khoan SET bi_khoa = ?, so_lan_sai_lien_tiep = ? WHERE ten_dang_nhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, tk.isBiKhoa());
            ps.setInt(2, tk.getSoLanSaiLienTiep());
            ps.setString(3, tk.getTenDangNhap());
            ps.executeUpdate();
        }
    }
}
