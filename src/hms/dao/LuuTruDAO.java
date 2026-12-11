package hms.dao;

import hms.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LuuTruDAO {
    public List<LuuTru> layDangO() throws SQLException {
        String sql = "SELECT * FROM luu_tru WHERE trang_thai = 'DANG_O' ORDER BY thoi_gian_nhan_thuc_te DESC";
        List<LuuTru> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(map(rs));
        }
        return ds;
    }

    public void taoLuuTru(LuuTru lt, List<KhachOCung> khachOCungs) throws SQLException {
        String sqlLT = "INSERT INTO luu_tru (ma_luu_tru, ma_phieu, thoi_gian_nhan_thuc_te, thoi_gian_tra_du_kien, trang_thai, so_the_khoa, ma_nv_check_in) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlKOC = "INSERT INTO khach_o_cung (ma_luu_tru, ho_ten, nam_sinh, loai_giay_to, so_giay_to) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlLT)) {
                    ps.setString(1, lt.getMaLuuTru());
                    ps.setString(2, lt.getMaPhieu());
                    ps.setTimestamp(3, Timestamp.valueOf(lt.getThoiGianNhanThucTe()));
                    ps.setTimestamp(4, Timestamp.valueOf(lt.getThoiGianTraDuKien()));
                    ps.setString(5, lt.getTrangThai().name());
                    ps.setString(6, lt.getSoTheKhoa());
                    ps.setString(7, lt.getMaNVCheckIn());
                    ps.executeUpdate();
                }
                if (khachOCungs != null && !khachOCungs.isEmpty()) {
                    try (PreparedStatement psK = c.prepareStatement(sqlKOC)) {
                        for (KhachOCung k : khachOCungs) {
                            psK.setString(1, lt.getMaLuuTru());
                            psK.setString(2, k.getHoTen());
                            psK.setInt(3, k.getNamSinh());
                            psK.setString(4, k.getLoaiGiayTo());
                            psK.setString(5, k.getSoGiayTo());
                            psK.addBatch();
                        }
                        psK.executeBatch();
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void capNhatCheckOut(LuuTru lt) throws SQLException {
        String sql = "UPDATE luu_tru SET thoi_gian_tra_thuc_te = ?, trang_thai = ? WHERE ma_luu_tru = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(lt.getThoiGianTraThucTe()));
            ps.setString(2, lt.getTrangThai().name());
            ps.setString(3, lt.getMaLuuTru());
            ps.executeUpdate();
        }
    }

    public void capNhatDoiPhong(String maLuuTru, String maPhieu, String phongCu, String phongMoi, String lyDo, String maNV) throws SQLException {
        String sqlCT = "UPDATE chi_tiet_dat_phong SET so_phong = ? WHERE ma_phieu = ? AND so_phong = ?";
        String sqlLS = "INSERT INTO lich_su_doi_phong (ma_luu_tru, phong_cu, phong_moi, ngay_doi, chenh_lech_gia, ly_do, ma_nv) VALUES (?, ?, ?, CURDATE(), 0, ?, ?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlCT)) {
                    ps.setString(1, phongMoi);
                    ps.setString(2, maPhieu);
                    ps.setString(3, phongCu);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps2 = c.prepareStatement(sqlLS)) {
                    ps2.setString(1, maLuuTru);
                    ps2.setString(2, phongCu);
                    ps2.setString(3, phongMoi);
                    ps2.setString(4, lyDo);
                    ps2.setString(5, maNV);
                    ps2.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private LuuTru map(ResultSet rs) throws SQLException {
        LuuTru lt = new LuuTru();
        lt.setMaLuuTru(rs.getString("ma_luu_tru"));
        lt.setMaPhieu(rs.getString("ma_phieu"));
        lt.setThoiGianNhanThucTe(rs.getTimestamp("thoi_gian_nhan_thuc_te").toLocalDateTime());
        lt.setThoiGianTraDuKien(rs.getTimestamp("thoi_gian_tra_du_kien").toLocalDateTime());
        Timestamp tt = rs.getTimestamp("thoi_gian_tra_thuc_te");
        if (tt != null) lt.setThoiGianTraThucTe(tt.toLocalDateTime());
        lt.setTrangThai(TrangThaiLuuTru.valueOf(rs.getString("trang_thai")));
        lt.setSoTheKhoa(rs.getString("so_the_khoa"));
        lt.setMaNVCheckIn(rs.getString("ma_nv_check_in"));
        return lt;
    }
}
