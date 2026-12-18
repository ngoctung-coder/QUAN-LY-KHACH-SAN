package hms.dao;

import hms.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {
    private static final long CACHE_TTL_MS = 30_000L;
    private static volatile List<KhachHang> cacheTatCaKH;
    private static volatile long cacheTatCaKHAt = 0L;

    public static void xoaCache() {
        cacheTatCaKH = null;
        cacheTatCaKHAt = 0L;
    }

    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        boolean laTatCa = (tuKhoa == null || tuKhoa.trim().isEmpty());
        long now = System.currentTimeMillis();
        if (laTatCa && cacheTatCaKH != null && (now - cacheTatCaKHAt) < CACHE_TTL_MS) {
            return new ArrayList<>(cacheTatCaKH);
        }
        String sql = "SELECT * FROM khach_hang WHERE ho_ten LIKE ? OR so_dien_thoai LIKE ? OR cccd LIKE ? ORDER BY ma_kh";
        List<KhachHang> ds = new ArrayList<>();
        String q = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(map(rs));
            }
        }
        if (laTatCa) {
            cacheTatCaKH = ds;
            cacheTatCaKHAt = now;
        }
        return new ArrayList<>(ds);
    }

    public KhachHang timTheoMa(String maKH) throws SQLException {
        String sql = "SELECT * FROM khach_hang WHERE ma_kh = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void themMoi(KhachHang kh) throws SQLException {
        String sql = "INSERT INTO khach_hang (ma_kh, ho_ten, ngay_sinh, gioi_tinh, cccd, passport, quoc_tich, so_dien_thoai, email, dia_chi, hang_khach, tong_chi_tieu) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kh.getMaKH());
            ps.setString(2, kh.getHoTen());
            ps.setDate(3, kh.getNgaySinh() != null ? Date.valueOf(kh.getNgaySinh()) : null);
            ps.setString(4, kh.getGioiTinh());
            ps.setString(5, kh.getCccd());
            ps.setString(6, kh.getPassport());
            ps.setString(7, kh.getQuocTich());
            ps.setString(8, kh.getSoDienThoai());
            ps.setString(9, kh.getEmail());
            ps.setString(10, kh.getDiaChi());
            ps.setString(11, kh.getHangKhach().name());
            ps.setDouble(12, kh.getTongChiTieu());
            ps.executeUpdate();
            xoaCache();
        }
    }

    private KhachHang map(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang();
        kh.setMaKH(rs.getString("ma_kh"));
        kh.setHoTen(rs.getString("ho_ten"));
        Date ns = rs.getDate("ngay_sinh");
        if (ns != null) kh.setNgaySinh(ns.toLocalDate());
        kh.setGioiTinh(rs.getString("gioi_tinh"));
        kh.setCccd(rs.getString("cccd"));
        kh.setPassport(rs.getString("passport"));
        kh.setQuocTich(rs.getString("quoc_tich"));
        kh.setSoDienThoai(rs.getString("so_dien_thoai"));
        kh.setEmail(rs.getString("email"));
        kh.setDiaChi(rs.getString("dia_chi"));
        kh.setHangKhach(HangKhach.valueOf(rs.getString("hang_khach")));
        kh.setTongChiTieu(rs.getDouble("tong_chi_tieu"));
        String mdsd = rs.getString("muc_danh_sach_den");
        if (mdsd != null) kh.setMucDanhSachDen(MucDanhSachDen.valueOf(mdsd));
        kh.setLyDoDanhSachDen(rs.getString("ly_do_danh_sach_den"));
        return kh;
    }
    public HangKhach capNhatHangTheoTongChiTieu(String maKH) throws SQLException {
        if (maKH == null || maKH.trim().isEmpty()) return HangKhach.THUONG;
        String sqlTong = "SELECT COALESCE(SUM(hd.da_thanh_toan + hd.tien_da_coc), 0) "
                + "FROM hoa_don hd "
                + "JOIN luu_tru lt ON hd.ma_luu_tru = lt.ma_luu_tru "
                + "JOIN phieu_dat_phong p ON lt.ma_phieu = p.ma_phieu "
                + "WHERE p.ma_kh = ?";
        double tongChiTieu = 0;
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sqlTong)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tongChiTieu = rs.getDouble(1);
                }
            }
        }
        HangKhach hangMoi = HangKhach.xacDinhHangTheoChiTieu(tongChiTieu);
        String sqlUpdate = "UPDATE khach_hang SET tong_chi_tieu = ?, hang_khach = ? WHERE ma_kh = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sqlUpdate)) {
            ps.setDouble(1, tongChiTieu);
            ps.setString(2, hangMoi.name());
            ps.setString(3, maKH);
            ps.executeUpdate();
        }
        return hangMoi;
    }
}
