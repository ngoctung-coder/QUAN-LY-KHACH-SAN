package hms.dao;

import hms.model.VatTuKho;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KhoHangDAO {
    private static volatile boolean daKhoiTao = false;

    public void damBaoBang() throws SQLException {
        if (daKhoiTao) {
            return;
        }
        String sql = "CREATE TABLE IF NOT EXISTS kho_hang ("
                + "ma_hang VARCHAR(20) PRIMARY KEY, "
                + "ten_hang VARCHAR(150) NOT NULL, "
                + "don_vi VARCHAR(30) NOT NULL, "
                + "ton_kho INT NOT NULL DEFAULT 0, "
                + "muc_toi_thieu INT NOT NULL DEFAULT 10"
                + ")";
        String sqlChiPhi = "CREATE TABLE IF NOT EXISTS chi_phi_nhap_kho ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "ma_hang VARCHAR(20), "
                + "ten_hang VARCHAR(150), "
                + "so_luong INT, "
                + "don_gia DECIMAL(15,2), "
                + "thanh_tien DECIMAL(15,2), "
                + "ngay_nhap TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String sqlSuDung = "CREATE TABLE IF NOT EXISTS su_dung_vat_tu ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "ma_luu_tru VARCHAR(20), "
                + "so_phong VARCHAR(10), "
                + "ma_hang VARCHAR(20), "
                + "ten_hang VARCHAR(150), "
                + "so_luong INT, "
                + "don_gia DECIMAL(15,2), "
                + "thanh_tien DECIMAL(15,2), "
                + "nguon VARCHAR(30), "
                + "thoi_gian TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
        try (Connection c = DBConnection.layKetNoi(); Statement st = c.createStatement()) {
            st.execute(sql);
            st.execute(sqlChiPhi);
            st.execute(sqlSuDung);
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kho_hang")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate("INSERT IGNORE INTO kho_hang(ma_hang, ten_hang, don_vi, ton_kho, muc_toi_thieu) VALUES "
                            + "('HH01', 'Nước suối Lavie 500ml', 'Chai', 120, 30), "
                            + "('HH02', 'Khăn tắm trắng lớn', 'Cái', 45, 20), "
                            + "('HH03', 'Bộ bàn chải & kem đánh răng', 'Bộ', 15, 25), "
                            + "('HH04', 'Dầu gội & sữa tắm mini', 'Chai', 80, 30), "
                            + "('HH05', 'Dao cạo râu', 'Cái', 100, 20)");
                } else {
                    st.executeUpdate("INSERT IGNORE INTO kho_hang(ma_hang, ten_hang, don_vi, ton_kho, muc_toi_thieu) VALUES "
                            + "('HH05', 'Dao cạo râu', 'Cái', 100, 20)");
                }
            }
            daKhoiTao = true;
        }
    }

    public List<VatTuKho> layTatCa() throws SQLException {
        damBaoBang();
        List<VatTuKho> ds = new ArrayList<>();
        String sql = "SELECT ma_hang, ten_hang, don_vi, ton_kho, muc_toi_thieu FROM kho_hang ORDER BY ma_hang";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new VatTuKho(
                        rs.getString("ma_hang"),
                        rs.getString("ten_hang"),
                        rs.getString("don_vi"),
                        rs.getInt("ton_kho"),
                        rs.getInt("muc_toi_thieu")
                ));
            }
        }
        return ds;
    }

    public void capNhatTonKho(String maHang, int delta) throws SQLException {
        damBaoBang();
        String sql = "UPDATE kho_hang SET ton_kho = ton_kho + ? WHERE ma_hang = ? AND (ton_kho + ?) >= 0";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, maHang);
            ps.setInt(3, delta);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Không thể cập nhật tồn kho (mã hàng không tồn tại hoặc xuất vượt tồn).");
            }
        }
    }

    public void them(VatTuKho vt) throws SQLException {
        damBaoBang();
        String sql = "INSERT INTO kho_hang(ma_hang, ten_hang, don_vi, ton_kho, muc_toi_thieu) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, vt.getMaHang());
            ps.setString(2, vt.getTenHang());
            ps.setString(3, vt.getDonVi());
            ps.setInt(4, vt.getTonKho());
            ps.setInt(5, vt.getMucToiThieu());
            ps.executeUpdate();
        }
    }

    public void sua(VatTuKho vt) throws SQLException {
        damBaoBang();
        String sql = "UPDATE kho_hang SET ten_hang = ?, don_vi = ?, ton_kho = ?, muc_toi_thieu = ? WHERE ma_hang = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, vt.getTenHang());
            ps.setString(2, vt.getDonVi());
            ps.setInt(3, vt.getTonKho());
            ps.setInt(4, vt.getMucToiThieu());
            ps.setString(5, vt.getMaHang());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy mã hàng để sửa: " + vt.getMaHang());
            }
        }
    }

    public void xoa(String maHang) throws SQLException {
        damBaoBang();
        String sql = "DELETE FROM kho_hang WHERE ma_hang = ?";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maHang);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy mã hàng để xóa: " + maHang);
            }
        }
    }

    public void ghiChiPhiNhapKho(String maHang, String tenHang, int soLuong, double donGia) throws SQLException {
        damBaoBang();
        double thanhTien = soLuong * donGia;
        String sql = "INSERT INTO chi_phi_nhap_kho(ma_hang, ten_hang, so_luong, don_gia, thanh_tien) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maHang);
            ps.setString(2, tenHang);
            ps.setInt(3, soLuong);
            ps.setDouble(4, donGia);
            ps.setDouble(5, thanhTien);
            ps.executeUpdate();
        }
    }

    public void nhapKhoKemChiPhi(String maHang, String tenHang, int soLuong, double donGia) throws SQLException {
        if (soLuong <= 0) {
            throw new SQLException("Số lượng nhập kho phải lớn hơn 0.");
        }
        if (donGia < 0) {
            throw new SQLException("Đơn giá nhập kho không được âm.");
        }
        damBaoBang();
        double thanhTien = soLuong * donGia;
        String sqlUpdate = "UPDATE kho_hang SET ton_kho = ton_kho + ? WHERE ma_hang = ?";
        String sqlInsert = "INSERT INTO chi_phi_nhap_kho(ma_hang, ten_hang, so_luong, don_gia, thanh_tien) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi()) {
            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement psUpdate = c.prepareStatement(sqlUpdate);
                 PreparedStatement psInsert = c.prepareStatement(sqlInsert)) {
                psUpdate.setInt(1, soLuong);
                psUpdate.setString(2, maHang);
                if (psUpdate.executeUpdate() == 0) {
                    throw new SQLException("Không tìm thấy mã hàng để nhập kho: " + maHang);
                }
                psInsert.setString(1, maHang);
                psInsert.setString(2, tenHang);
                psInsert.setInt(3, soLuong);
                psInsert.setDouble(4, donGia);
                psInsert.setDouble(5, thanhTien);
                psInsert.executeUpdate();
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    c.rollback();
                } catch (SQLException ignored) {
                }
                throw ex;
            } finally {
                try {
                    c.setAutoCommit(oldAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public double tongChiPhiNhapKho() throws SQLException {
        damBaoBang();
        String sql = "SELECT COALESCE(SUM(thanh_tien), 0) FROM chi_phi_nhap_kho";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0;
    }

    public double layTongChiPhiNhapKho() throws SQLException {
        return tongChiPhiNhapKho();
    }

    public void xuatVatTuSuDung(String maLuuTru, String soPhong, String maHang, String tenHang,
                                  int soLuong, double donGia, String nguon) throws SQLException {
        if (soLuong <= 0) {
            return;
        }
        if (donGia < 0) {
            throw new SQLException("Đơn giá vật tư không được âm.");
        }
        damBaoBang();
        double thanhTien = soLuong * donGia;
        String sqlUpdate = "UPDATE kho_hang SET ton_kho = ton_kho - ? WHERE ma_hang = ? AND (ton_kho - ?) >= 0";
        String sqlInsert = "INSERT INTO su_dung_vat_tu(ma_luu_tru, so_phong, ma_hang, ten_hang, so_luong, don_gia, thanh_tien, nguon) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.layKetNoi()) {
            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement psUpdate = c.prepareStatement(sqlUpdate);
                 PreparedStatement psInsert = c.prepareStatement(sqlInsert)) {
                psUpdate.setInt(1, soLuong);
                psUpdate.setString(2, maHang);
                psUpdate.setInt(3, soLuong);
                if (psUpdate.executeUpdate() == 0) {
                    throw new SQLException("Không thể xuất vật tư (mã hàng không tồn tại hoặc không đủ tồn kho): " + maHang);
                }
                psInsert.setString(1, maLuuTru);
                psInsert.setString(2, soPhong);
                psInsert.setString(3, maHang);
                psInsert.setString(4, tenHang);
                psInsert.setInt(5, soLuong);
                psInsert.setDouble(6, donGia);
                psInsert.setDouble(7, thanhTien);
                psInsert.setString(8, nguon);
                psInsert.executeUpdate();
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    c.rollback();
                } catch (SQLException ignored) {
                }
                throw ex;
            } finally {
                try {
                    c.setAutoCommit(oldAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public double tongTienGoiThem(String maLuuTru) throws SQLException {
        damBaoBang();
        String sql = "SELECT COALESCE(SUM(thanh_tien), 0) FROM su_dung_vat_tu WHERE ma_luu_tru = ? AND nguon = 'GOI_THEM'";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maLuuTru);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0;
    }

    public List<Object[]> layLichSuNhapKho() throws SQLException {
        damBaoBang();
        List<Object[]> ds = new ArrayList<>();
        String sql = "SELECT id, ma_hang, ten_hang, so_luong, don_gia, thanh_tien, ngay_nhap "
                + "FROM chi_phi_nhap_kho ORDER BY ngay_nhap DESC, id DESC";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("ma_hang"),
                        rs.getString("ten_hang"),
                        rs.getInt("so_luong"),
                        rs.getDouble("don_gia"),
                        rs.getDouble("thanh_tien"),
                        rs.getTimestamp("ngay_nhap")
                });
            }
        }
        return ds;
    }

    public List<Object[]> layLichSuSuDungVatTu() throws SQLException {
        damBaoBang();
        List<Object[]> ds = new ArrayList<>();
        String sql = "SELECT id, ma_luu_tru, so_phong, ma_hang, ten_hang, so_luong, don_gia, thanh_tien, nguon, thoi_gian "
                + "FROM su_dung_vat_tu ORDER BY thoi_gian DESC, id DESC";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("ma_luu_tru"),
                        rs.getString("so_phong"),
                        rs.getString("ma_hang"),
                        rs.getString("ten_hang"),
                        rs.getInt("so_luong"),
                        rs.getDouble("don_gia"),
                        rs.getDouble("thanh_tien"),
                        rs.getString("nguon"),
                        rs.getTimestamp("thoi_gian")
                });
            }
        }
        return ds;
    }
}
