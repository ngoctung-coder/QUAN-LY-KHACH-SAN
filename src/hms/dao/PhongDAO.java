package hms.dao;

import hms.model.Phong;
import hms.model.TrangThaiPhong;
import hms.model.VaiTro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PhongDAO {

    private static final String SELECT =
            "SELECT so_phong, tang, ma_loai, trang_thai, ngung_su_dung FROM phong";

    public List<Phong> timTatCa(TrangThaiPhong loc) {
        String sql = SELECT + (loc == null ? "" : " WHERE trang_thai = ?") + " ORDER BY so_phong";
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (loc != null) ps.setString(1, loc.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<Phong> ds = new ArrayList<>();
                while (rs.next()) ds.add(anh(rs));
                return ds;
            }
        } catch (SQLException e) {
            throw loi(e);
        }
    }

    public Phong timTheoSo(String soPhong) {
        try (Connection c = DBConnection.layKetNoi();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE so_phong = ?")) {
            ps.setString(1, soPhong);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? anh(rs) : null;
            }
        } catch (SQLException e) {
            throw loi(e);
        }
    }

    /**
     * Cập nhật có điều kiện: chỉ ghi khi phòng vẫn đang ở trạng thái cũ.
     * Trả về false nếu trạng thái đã bị thay đổi bởi thao tác khác.
     * Ghi nhật ký trong cùng một transaction.
     */
    public boolean capNhatTrangThai(String soPhong, TrangThaiPhong tu, TrangThaiPhong den,
                                    VaiTro vaiTro, String ghiChu) {
        try (Connection c = DBConnection.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE phong SET trang_thai = ? WHERE so_phong = ? AND trang_thai = ?")) {
                    ps.setString(1, den.name());
                    ps.setString(2, soPhong);
                    ps.setString(3, tu.name());
                    if (ps.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO nhat_ky_phong (so_phong, tu_trang_thai, den_trang_thai, vai_tro, ghi_chu)"
                                + " VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, soPhong);
                    ps.setString(2, tu.name());
                    ps.setString(3, den.name());
                    ps.setString(4, vaiTro.name());
                    ps.setString(5, ghiChu);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw loi(e);
        }
    }

    private Phong anh(ResultSet rs) throws SQLException {
        return new Phong(
                rs.getString("so_phong"),
                rs.getInt("tang"),
                rs.getString("ma_loai"),
                TrangThaiPhong.valueOf(rs.getString("trang_thai")),
                rs.getBoolean("ngung_su_dung"));
    }

    private static IllegalStateException loi(SQLException e) {
        return new IllegalStateException("Lỗi cơ sở dữ liệu: " + e.getMessage(), e);
    }
}
