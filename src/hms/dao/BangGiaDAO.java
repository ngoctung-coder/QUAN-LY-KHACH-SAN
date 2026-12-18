package hms.dao;

import hms.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BangGiaDAO {
    private static final long CACHE_TTL_MS = 60_000L;
    private static volatile List<BangGia> cacheBangGia;
    private static volatile long cacheBangGiaAt = 0L;
    private static final java.util.Map<String, LoaiPhong> cacheLoaiPhong = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long cacheLoaiPhongAt = 0L;

    public List<BangGia> layTatCa() throws SQLException {
        long now = System.currentTimeMillis();
        if (cacheBangGia != null && (now - cacheBangGiaAt) < CACHE_TTL_MS) {
            return new ArrayList<>(cacheBangGia);
        }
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
        cacheBangGia = ds;
        cacheBangGiaAt = now;
        return new ArrayList<>(ds);
    }

    public LoaiPhong timLoaiPhong(String maLoai) throws SQLException {
        if (maLoai == null) return null;
        long now = System.currentTimeMillis();
        if ((now - cacheLoaiPhongAt) < CACHE_TTL_MS && cacheLoaiPhong.containsKey(maLoai)) {
            return cacheLoaiPhong.get(maLoai);
        }
        String sql = "SELECT * FROM loai_phong";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            cacheLoaiPhong.clear();
            while (rs.next()) {
                LoaiPhong lp = new LoaiPhong(
                    rs.getString("ma"),
                    rs.getString("ten"),
                    rs.getInt("suc_chua"),
                    rs.getDouble("gia_dem"),
                    rs.getDouble("gia_gio"),
                    rs.getString("tien_nghi"),
                    rs.getBoolean("ngung_su_dung")
                );
                cacheLoaiPhong.put(lp.getMa(), lp);
            }
            cacheLoaiPhongAt = now;
        }
        return cacheLoaiPhong.get(maLoai);
    }
}
