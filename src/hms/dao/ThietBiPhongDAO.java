package hms.dao;

import hms.model.ThietBiPhong;
import hms.model.TinhTrangThietBi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ThietBiPhongDAO {

    public void damBaoBang() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS thiet_bi_phong ("
                + "ma_thiet_bi VARCHAR(20) PRIMARY KEY, "
                + "so_phong VARCHAR(10) NOT NULL, "
                + "ten_thiet_bi VARCHAR(100) NOT NULL, "
                + "gia_mua_moi DECIMAL(15,2) NOT NULL DEFAULT 0, "
                + "ngay_mua DATE NOT NULL, "
                + "tuoi_tho_nam INT NOT NULL DEFAULT 5, "
                + "tinh_trang VARCHAR(20) NOT NULL DEFAULT 'BINH_THUONG'"
                + ")";
        try (Connection c = DBConnection.layKetNoi(); Statement st = c.createStatement()) {
            st.execute(sql);
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM thiet_bi_phong")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate("INSERT INTO thiet_bi_phong(ma_thiet_bi, so_phong, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, tinh_trang) VALUES "
                            + "('TB101_1', '101', 'Smart TV Samsung 43 inch', 10000000, '2024-01-01', 5, 'BINH_THUONG'), "
                            + "('TB101_2', '101', 'Ấm đun siêu tốc', 500000, '2024-06-01', 3, 'BINH_THUONG'), "
                            + "('TB102_1', '102', 'Smart TV Samsung 43 inch', 10000000, '2024-01-01', 5, 'BINH_THUONG'), "
                            + "('TB201_1', '201', 'Tủ lạnh mini Aqua', 4500000, '2023-06-01', 5, 'BINH_THUONG')");
                }
            }
        }
    }

    public List<ThietBiPhong> layTheoPhong(String soPhong) throws SQLException {
        damBaoBang();
        List<ThietBiPhong> ds = new ArrayList<>();
        String sql = "SELECT ma_thiet_bi, so_phong, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, tinh_trang "
                + "FROM thiet_bi_phong WHERE so_phong = ? ORDER BY ma_thiet_bi";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, soPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ThietBiPhong tb = new ThietBiPhong();
                    tb.setMaThietBi(rs.getString("ma_thiet_bi"));
                    tb.setSoPhong(rs.getString("so_phong"));
                    tb.setTenThietBi(rs.getString("ten_thiet_bi"));
                    tb.setGiaMuaMoi(rs.getBigDecimal("gia_mua_moi"));
                    Date d = rs.getDate("ngay_mua");
                    if (d != null) {
                        tb.setNgayMua(d.toLocalDate());
                    }
                    tb.setTuoiThoNam(rs.getInt("tuoi_tho_nam"));
                    tb.setTinhTrang(TinhTrangThietBi.valueOf(rs.getString("tinh_trang")));
                    ds.add(tb);
                }
            }
        }
        return ds;
    }

    public void them(ThietBiPhong tb) throws SQLException {
        damBaoBang();
        String sql = "INSERT INTO thiet_bi_phong(ma_thiet_bi, so_phong, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, tinh_trang) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tb.getMaThietBi());
            ps.setString(2, tb.getSoPhong());
            ps.setString(3, tb.getTenThietBi());
            ps.setBigDecimal(4, tb.getGiaMuaMoi());
            ps.setDate(5, Date.valueOf(tb.getNgayMua()));
            ps.setInt(6, tb.getTuoiThoNam());
            ps.setString(7, tb.getTinhTrang().name());
            ps.executeUpdate();
        }
    }

    public void capNhatTinhTrang(String maThietBi, TinhTrangThietBi tinhTrang) throws SQLException {
        damBaoBang();
        String sql = "UPDATE thiet_bi_phong SET tinh_trang = ? WHERE ma_thiet_bi = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tinhTrang.name());
            ps.setString(2, maThietBi);
            ps.executeUpdate();
        }
    }
}
