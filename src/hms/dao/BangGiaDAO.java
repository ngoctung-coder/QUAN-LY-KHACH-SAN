package hms.dao;

import hms.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BangGiaDAO {
    public List<BangGia> layTatCa() throws SQLException {
        String sql = "SELECT * FROM bang_gia";
        List<BangGia> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new BangGia(
                    rs.getString("ma_bang_gia"),
                    rs.getString("ten_bang_gia"),
                    LoaiBangGia.valueOf(rs.getString("loai_bang_gia")),
                    rs.getDate("ngay_bat_dau").toLocalDate(),
                    rs.getDate("ngay_ket_thuc").toLocalDate(),
                    rs.getString("ma_loai_phong"),
                    rs.getDouble("he_so")
                ));
            }
        }
        return ds;
    }

    public LoaiPhong timLoaiPhong(String maLoai) throws SQLException {
        String sql = "SELECT * FROM loai_phong WHERE ma = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maLoai);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new LoaiPhong(
                    rs.getString("ma"),
                    rs.getString("ten"),
                    rs.getInt("suc_chua"),
                    rs.getDouble("gia_dem"),
                    rs.getDouble("gia_gio"),
                    rs.getString("tien_nghi"),
                    rs.getBoolean("ngung_su_dung")
                );
            }
        }
    }
}
