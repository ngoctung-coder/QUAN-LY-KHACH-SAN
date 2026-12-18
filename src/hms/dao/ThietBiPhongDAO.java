package hms.dao;

import hms.model.NhomThietBi;
import hms.model.ThietBiPhong;
import hms.model.TinhTrangThietBi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ThietBiPhongDAO {

    /**
     * Danh mục thiết bị tiêu chuẩn (5 nhóm: Điện tử, Nội thất, Đồ vải, Đồ vệ sinh, Khác) kèm tuổi thọ chuẩn
     * để tự động trang bị và lưu riêng vào từng phòng một.
     */
    private static final Object[][] DANH_MUC_MAU_THEO_PHONG = {
        {"DT1", NhomThietBi.DIEN_TU,    "Smart TV 43 inch",                      "10000000", "2024-01-15", 5,  1},
        {"DT2", NhomThietBi.DIEN_TU,    "Điều hòa Inverter 1.5HP",               "12000000", "2024-01-15", 7,  1},
        {"DT3", NhomThietBi.DIEN_TU,    "Tủ lạnh mini & Ấm đun siêu tốc",        "4500000",  "2024-03-01", 5,  1},
        {"NT1", NhomThietBi.NOI_THAT,   "Giường ngủ gỗ & Đệm lò xo cao cấp",     "15000000", "2023-06-01", 10, 1},
        {"NT2", NhomThietBi.NOI_THAT,   "Tủ quần áo & Bàn trang điểm",           "8000000",  "2023-06-01", 10, 1},
        {"DV1", NhomThietBi.DO_VAI,     "Bộ chăn ga gối cotton cao cấp",         "2200000",  "2025-01-01", 2,  1},
        {"DV2", NhomThietBi.DO_VAI,     "Bộ khăn tắm lớn & Thảm lau chân",       "600000",   "2025-01-01", 2,  2},
        {"VS1", NhomThietBi.DO_VE_SINH, "Bồn cầu & Lavabo sứ cao cấp",           "7500000",  "2023-06-01", 10, 1},
        {"VS2", NhomThietBi.DO_VE_SINH, "Vòi sen nóng lạnh & Gương phòng tắm",   "3200000",  "2024-01-15", 7,  1},
        {"KH1", NhomThietBi.KHAC,       "Bộ ly thủy tinh, Khay trà & Thùng rác", "450000",   "2024-06-01", 3,  2}
    };

    private static volatile boolean daKhoiTao = false;

    public void damBaoBang() throws SQLException {
        if (daKhoiTao) {
            return;
        }
        String sql = "CREATE TABLE IF NOT EXISTS thiet_bi_phong ("
                + "ma_thiet_bi VARCHAR(30) PRIMARY KEY, "
                + "so_phong VARCHAR(10) NOT NULL, "
                + "nhom_thiet_bi VARCHAR(30) NOT NULL DEFAULT 'KHAC', "
                + "ten_thiet_bi VARCHAR(120) NOT NULL, "
                + "gia_mua_moi DECIMAL(15,2) NOT NULL DEFAULT 0, "
                + "ngay_mua DATE NOT NULL, "
                + "tuoi_tho_nam INT NOT NULL DEFAULT 5, "
                + "so_luong INT NOT NULL DEFAULT 1, "
                + "so_luong_hu_hong INT NOT NULL DEFAULT 0, "
                + "tinh_trang VARCHAR(20) NOT NULL DEFAULT 'BINH_THUONG'"
                + ")";
        try (Connection c = DBConnection.layKetNoi(); Statement st = c.createStatement()) {
            st.execute(sql);
            try (ResultSet rsCount = st.executeQuery("SELECT COUNT(*) FROM thiet_bi_phong")) {
                if (rsCount.next() && rsCount.getInt(1) > 0) {
                    daKhoiTao = true;
                    return;
                }
            }
            try { st.execute("ALTER TABLE thiet_bi_phong MODIFY COLUMN ma_thiet_bi VARCHAR(30)"); } catch (SQLException ignored) {}
            try { st.execute("ALTER TABLE thiet_bi_phong MODIFY COLUMN ten_thiet_bi VARCHAR(120) NOT NULL"); } catch (SQLException ignored) {}
            try { st.execute("ALTER TABLE thiet_bi_phong ADD COLUMN nhom_thiet_bi VARCHAR(30) NOT NULL DEFAULT 'KHAC'"); } catch (SQLException ignored) {}
            try { st.execute("ALTER TABLE thiet_bi_phong ADD COLUMN so_luong INT NOT NULL DEFAULT 1"); } catch (SQLException ignored) {}
            try { st.execute("ALTER TABLE thiet_bi_phong ADD COLUMN so_luong_hu_hong INT NOT NULL DEFAULT 0"); } catch (SQLException ignored) {}

            // Đồng bộ phân loại nhóm cho các bản ghi mẫu cũ (nếu có)
            st.executeUpdate("UPDATE thiet_bi_phong SET nhom_thiet_bi = 'DIEN_TU' "
                    + "WHERE nhom_thiet_bi = 'KHAC' AND (ten_thiet_bi LIKE '%TV%' OR ten_thiet_bi LIKE '%Tủ lạnh%' OR ten_thiet_bi LIKE '%Ấm đun%')");

            damBaoTrangBiChoTatCaPhong(c);
            daKhoiTao = true;
        }
    }

    private void damBaoTrangBiChoTatCaPhong(Connection c) throws SQLException {
        List<String> dsSoPhong = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT so_phong FROM phong ORDER BY so_phong")) {
            while (rs.next()) {
                String sp = rs.getString("so_phong");
                if (sp != null && !sp.trim().isEmpty()) {
                    dsSoPhong.add(sp.trim());
                }
            }
        } catch (SQLException ignored) {
            // Bảng phong có thể chưa có khi test độc lập
        }
        if (dsSoPhong.isEmpty()) {
            dsSoPhong.add("101");
            dsSoPhong.add("102");
            dsSoPhong.add("201");
        }
        for (String sp : dsSoPhong) {
            trangBiDanhMucMauChoPhong(c, sp);
        }
    }

    private void trangBiDanhMucMauChoPhong(Connection c, String soPhong) throws SQLException {
        String sqlInsert = "INSERT IGNORE INTO thiet_bi_phong("
                + "ma_thiet_bi, so_phong, nhom_thiet_bi, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, so_luong, so_luong_hu_hong, tinh_trang"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 'BINH_THUONG')";
        try (PreparedStatement ps = c.prepareStatement(sqlInsert)) {
            for (Object[] mau : DANH_MUC_MAU_THEO_PHONG) {
                String hauTo = (String) mau[0];
                NhomThietBi nhom = (NhomThietBi) mau[1];
                String ten = (String) mau[2];
                BigDecimal gia = new BigDecimal((String) mau[3]);
                Date ngayMua = Date.valueOf((String) mau[4]);
                int tuoiTho = (Integer) mau[5];
                int soLuong = (Integer) mau[6];

                ps.setString(1, "TB" + soPhong + "_" + hauTo);
                ps.setString(2, soPhong);
                ps.setString(3, nhom.name());
                ps.setString(4, ten);
                ps.setBigDecimal(5, gia);
                ps.setDate(6, ngayMua);
                ps.setInt(7, tuoiTho);
                ps.setInt(8, soLuong);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<ThietBiPhong> layTheoPhong(String soPhong) throws SQLException {
        damBaoBang();
        List<ThietBiPhong> ds = new ArrayList<>();
        String sql = "SELECT ma_thiet_bi, so_phong, nhom_thiet_bi, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, so_luong, so_luong_hu_hong, tinh_trang "
                + "FROM thiet_bi_phong WHERE so_phong = ? ORDER BY FIELD(nhom_thiet_bi, 'DIEN_TU', 'NOI_THAT', 'DO_VAI', 'DO_VE_SINH', 'KHAC'), ma_thiet_bi";
        try (Connection c = DBConnection.layKetNoi()) {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, soPhong);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(mapRow(rs));
                    }
                }
            }
            if (ds.isEmpty() && soPhong != null && !soPhong.trim().isEmpty()) {
                trangBiDanhMucMauChoPhong(c, soPhong.trim());
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, soPhong.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ds.add(mapRow(rs));
                        }
                    }
                }
            }
        }
        return ds;
    }

    private ThietBiPhong mapRow(ResultSet rs) throws SQLException {
        ThietBiPhong tb = new ThietBiPhong();
        tb.setMaThietBi(rs.getString("ma_thiet_bi"));
        tb.setSoPhong(rs.getString("so_phong"));
        tb.setNhomThietBi(NhomThietBi.fromCode(rs.getString("nhom_thiet_bi")));
        tb.setTenThietBi(rs.getString("ten_thiet_bi"));
        tb.setGiaMuaMoi(rs.getBigDecimal("gia_mua_moi"));
        Date d = rs.getDate("ngay_mua");
        if (d != null) {
            tb.setNgayMua(d.toLocalDate());
        }
        tb.setTuoiThoNam(rs.getInt("tuoi_tho_nam"));
        tb.setSoLuong(rs.getInt("so_luong"));
        tb.setTinhTrang(TinhTrangThietBi.valueOf(rs.getString("tinh_trang")));
        tb.setSoLuongHuHong(rs.getInt("so_luong_hu_hong"));
        return tb;
    }

    public void them(ThietBiPhong tb) throws SQLException {
        if (tb.getNgayMua() != null && tb.getNgayMua().isAfter(java.time.LocalDate.now())) {
            throw new SQLException("Ngày mua thiết bị phải là hôm nay hoặc trong quá khứ.");
        }
        damBaoBang();
        String sql = "INSERT INTO thiet_bi_phong("
                + "ma_thiet_bi, so_phong, nhom_thiet_bi, ten_thiet_bi, gia_mua_moi, ngay_mua, tuoi_tho_nam, so_luong, so_luong_hu_hong, tinh_trang"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tb.getMaThietBi());
            ps.setString(2, tb.getSoPhong());
            ps.setString(3, tb.getNhomThietBi().name());
            ps.setString(4, tb.getTenThietBi());
            ps.setBigDecimal(5, tb.getGiaMuaMoi());
            ps.setDate(6, Date.valueOf(tb.getNgayMua()));
            ps.setInt(7, tb.getTuoiThoNam());
            ps.setInt(8, tb.getSoLuong());
            ps.setInt(9, tb.getSoLuongHuHong());
            ps.setString(10, tb.getTinhTrang().name());
            ps.executeUpdate();
        }
    }

    public void sua(ThietBiPhong tb) throws SQLException {
        if (tb.getNgayMua() != null && tb.getNgayMua().isAfter(java.time.LocalDate.now())) {
            throw new SQLException("Ngày mua thiết bị phải là hôm nay hoặc trong quá khứ.");
        }
        damBaoBang();
        String sql = "UPDATE thiet_bi_phong SET nhom_thiet_bi = ?, ten_thiet_bi = ?, gia_mua_moi = ?, "
                + "ngay_mua = ?, tuoi_tho_nam = ?, so_luong = ?, so_luong_hu_hong = ?, tinh_trang = ? "
                + "WHERE ma_thiet_bi = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tb.getNhomThietBi().name());
            ps.setString(2, tb.getTenThietBi());
            ps.setBigDecimal(3, tb.getGiaMuaMoi());
            ps.setDate(4, Date.valueOf(tb.getNgayMua()));
            ps.setInt(5, tb.getTuoiThoNam());
            ps.setInt(6, tb.getSoLuong());
            ps.setInt(7, tb.getSoLuongHuHong());
            ps.setString(8, tb.getTinhTrang().name());
            ps.setString(9, tb.getMaThietBi());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy mã thiết bị để cập nhật: " + tb.getMaThietBi());
            }
        }
    }

    public void xoa(String maThietBi) throws SQLException {
        damBaoBang();
        String sql = "DELETE FROM thiet_bi_phong WHERE ma_thiet_bi = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maThietBi);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy mã thiết bị để xóa: " + maThietBi);
            }
        }
    }

    public void capNhatTinhTrang(String maThietBi, TinhTrangThietBi tinhTrang) throws SQLException {
        capNhatTinhTrang(maThietBi, tinhTrang, (tinhTrang == TinhTrangThietBi.BINH_THUONG) ? 0 : 1);
    }

    public void capNhatTinhTrang(String maThietBi, TinhTrangThietBi tinhTrang, int soLuongHuHong) throws SQLException {
        damBaoBang();
        String sql = "UPDATE thiet_bi_phong SET tinh_trang = ?, so_luong_hu_hong = ? WHERE ma_thiet_bi = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tinhTrang.name());
            ps.setInt(2, (tinhTrang == TinhTrangThietBi.BINH_THUONG) ? 0 : Math.max(1, soLuongHuHong));
            ps.setString(3, maThietBi);
            ps.executeUpdate();
        }
    }
}
