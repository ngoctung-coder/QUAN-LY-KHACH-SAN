package hms.dao;

import hms.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PhieuDatPhongDAO {
    public List<PhieuDatPhong> layTatCa() throws SQLException {
        String sql = "SELECT * FROM phieu_dat_phong ORDER BY ngay_lap DESC";
        String sqlAllCT = "SELECT * FROM chi_tiet_dat_phong";
        List<PhieuDatPhong> ds = new ArrayList<>();
        java.util.Map<String, List<ChiTietDatPhong>> ctMap = new java.util.HashMap<>();
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement psCT = c.prepareStatement(sqlAllCT);
                 ResultSet rsCT = psCT.executeQuery()) {
                while (rsCT.next()) {
                    String maPhieu = rsCT.getString("ma_phieu");
                    ChiTietDatPhong ct = new ChiTietDatPhong(
                        maPhieu,
                        rsCT.getString("so_phong"),
                        rsCT.getDouble("gia_ap_dung"),
                        rsCT.getInt("so_nguoi_lon"),
                        rsCT.getInt("so_tre_em")
                    );
                    ct.setId(rsCT.getInt("id"));
                    ctMap.computeIfAbsent(maPhieu, k -> new ArrayList<>()).add(ct);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhieuDatPhong p = mapPhieu(rs);
                    p.setChiTietList(ctMap.getOrDefault(p.getMaPhieu(), new ArrayList<>()));
                    ds.add(p);
                }
            }
        }
        return ds;
    }

    public List<String> timPhongBiChongLich(LocalDate ngayNhan, LocalDate ngayTra) throws SQLException {
        // BR-03: nhanA < traB && nhanB < traA (nửa mở), bỏ qua DA_HUY, KHONG_DEN và DA_HOAN_THANH
        String sql = "SELECT DISTINCT ct.so_phong FROM chi_tiet_dat_phong ct " +
                     "JOIN phieu_dat_phong p ON ct.ma_phieu = p.ma_phieu " +
                     "WHERE p.trang_thai NOT IN ('DA_HUY', 'KHONG_DEN', 'DA_HOAN_THANH') " +
                     "AND p.ngay_nhan < ? AND ? < p.ngay_tra";
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngayTra));
            ps.setDate(2, Date.valueOf(ngayNhan));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(rs.getString("so_phong"));
            }
        }
        return ds;
    }

    /**
     * Lấy lịch đặt / lưu trú hiệu lực của từng phòng tại một ngày cụ thể (ngay_nhan <= ngay < ngay_tra).
     * Value có dạng: "TRANG_THAI_PHIEU|ngay_nhan -> ngay_tra".
     */
    public java.util.Map<String, String> layLichDatTheoNgay(LocalDate ngay) throws SQLException {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        String sql = "SELECT ct.so_phong, p.trang_thai, p.ngay_nhan, p.ngay_tra "
                + "FROM chi_tiet_dat_phong ct "
                + "JOIN phieu_dat_phong p ON ct.ma_phieu = p.ma_phieu "
                + "WHERE p.trang_thai IN ('DA_XAC_NHAN', 'DANG_XU_LY', 'DA_NHAN_PHONG') "
                + "AND p.ngay_nhan <= ? AND p.ngay_tra > ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngay));
            ps.setDate(2, Date.valueOf(ngay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String soPhong = rs.getString("so_phong");
                    String tt = rs.getString("trang_thai");
                    String khoang = rs.getDate("ngay_nhan") + " -> " + rs.getDate("ngay_tra");
                    map.put(soPhong, tt + "|" + khoang);
                }
            }
        }
        return map;
    }

    public void luuPhieuMoi(PhieuDatPhong p, DatCoc coc) throws SQLException {
        String sqlPhieu = "INSERT INTO phieu_dat_phong (ma_phieu, ma_kh, ma_nv_lap, ngay_lap, ngay_nhan, ngay_tra, kenh_dat, trang_thai, han_giu_phong, yeu_cau_dac_biet, la_phieu_doan, ten_doan, so_thanh_vien, gop_hoa_don) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO chi_tiet_dat_phong (ma_phieu, so_phong, gia_ap_dung, so_nguoi_lon, so_tre_em) VALUES (?, ?, ?, ?, ?)";
        String sqlCoc = "INSERT INTO dat_coc (ma_coc, ma_phieu, so_tien, hinh_thuc, trang_thai, thoi_gian, ma_nv_thuc_hien, ghi_chu) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlPhieu)) {
                    ps.setString(1, p.getMaPhieu());
                    ps.setString(2, p.getMaKH());
                    ps.setString(3, p.getMaNVLap());
                    ps.setTimestamp(4, Timestamp.valueOf(p.getNgayLap()));
                    ps.setDate(5, Date.valueOf(p.getNgayNhan()));
                    ps.setDate(6, Date.valueOf(p.getNgayTra()));
                    ps.setString(7, p.getKenhDat().name());
                    ps.setString(8, p.getTrangThai().name());
                    ps.setTimestamp(9, p.getHanGiuPhong() != null ? Timestamp.valueOf(p.getHanGiuPhong()) : null);
                    ps.setString(10, p.getYeuCauDacBiet());
                    ps.setBoolean(11, p.laPhieuDoan());
                    if (p instanceof PhieuDatPhongDoan) {
                        PhieuDatPhongDoan pd = (PhieuDatPhongDoan) p;
                        ps.setString(12, pd.getTenDoan());
                        ps.setInt(13, pd.getSoThanhVien());
                        ps.setBoolean(14, pd.isGopHoaDon());
                    } else {
                        ps.setNull(12, Types.VARCHAR);
                        ps.setInt(13, 0);
                        ps.setBoolean(14, true);
                    }
                    ps.executeUpdate();
                }
                try (PreparedStatement psCT = c.prepareStatement(sqlCT)) {
                    for (ChiTietDatPhong ct : p.getChiTietList()) {
                        psCT.setString(1, p.getMaPhieu());
                        psCT.setString(2, ct.getSoPhong());
                        psCT.setDouble(3, ct.getGiaApDung());
                        psCT.setInt(4, ct.getSoNguoiLon());
                        psCT.setInt(5, ct.getSoTreEm());
                        psCT.addBatch();
                    }
                    psCT.executeBatch();
                }
                if (coc != null && coc.getSoTien() > 0) {
                    try (PreparedStatement psCoc = c.prepareStatement(sqlCoc)) {
                        psCoc.setString(1, coc.getMaCoc());
                        psCoc.setString(2, p.getMaPhieu());
                        psCoc.setDouble(3, coc.getSoTien());
                        psCoc.setString(4, coc.getHinhThuc().name());
                        psCoc.setString(5, coc.getTrangThai().name());
                        psCoc.setTimestamp(6, Timestamp.valueOf(coc.getThoiGian()));
                        psCoc.setString(7, coc.getMaNVThucHien());
                        psCoc.setString(8, coc.getGhiChu());
                        psCoc.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void capNhatTrangThai(String maPhieu, TrangThaiDatPhong trangThaiMoi) throws SQLException {
        String sql = "UPDATE phieu_dat_phong SET trang_thai = ? WHERE ma_phieu = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi.name());
            ps.setString(2, maPhieu);
            ps.executeUpdate();
        }
    }

    public double tongTienDaCoc(String maPhieu) throws SQLException {
        String sql = "SELECT COALESCE(SUM(so_tien), 0) FROM dat_coc WHERE ma_phieu = ? AND trang_thai IN ('DA_NHAN', 'DA_CHUYEN_VAO_HOA_DON')";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private List<ChiTietDatPhong> layChiTiet(Connection c, String maPhieu) throws SQLException {
        String sql = "SELECT * FROM chi_tiet_dat_phong WHERE ma_phieu = ?";
        List<ChiTietDatPhong> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPhieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietDatPhong ct = new ChiTietDatPhong(
                        rs.getString("ma_phieu"),
                        rs.getString("so_phong"),
                        rs.getDouble("gia_ap_dung"),
                        rs.getInt("so_nguoi_lon"),
                        rs.getInt("so_tre_em")
                    );
                    ct.setId(rs.getInt("id"));
                    list.add(ct);
                }
            }
        }
        return list;
    }

    private PhieuDatPhong mapPhieu(ResultSet rs) throws SQLException {
        boolean laDoan = rs.getBoolean("la_phieu_doan");
        PhieuDatPhong p = laDoan ? new PhieuDatPhongDoan() : new PhieuDatPhong();
        p.setMaPhieu(rs.getString("ma_phieu"));
        p.setMaKH(rs.getString("ma_kh"));
        p.setMaNVLap(rs.getString("ma_nv_lap"));
        p.setNgayLap(rs.getTimestamp("ngay_lap").toLocalDateTime());
        p.setNgayNhan(rs.getDate("ngay_nhan").toLocalDate());
        p.setNgayTra(rs.getDate("ngay_tra").toLocalDate());
        p.setKenhDat(KenhDat.valueOf(rs.getString("kenh_dat")));
        p.setTrangThai(TrangThaiDatPhong.valueOf(rs.getString("trang_thai")));
        Timestamp hg = rs.getTimestamp("han_giu_phong");
        if (hg != null) p.setHanGiuPhong(hg.toLocalDateTime());
        p.setYeuCauDacBiet(rs.getString("yeu_cau_dac_biet"));
        if (laDoan) {
            PhieuDatPhongDoan pd = (PhieuDatPhongDoan) p;
            pd.setTenDoan(rs.getString("ten_doan"));
            pd.setSoThanhVien(rs.getInt("so_thanh_vien"));
            pd.setGopHoaDon(rs.getBoolean("gop_hoa_don"));
        }
        return p;
    }
}
