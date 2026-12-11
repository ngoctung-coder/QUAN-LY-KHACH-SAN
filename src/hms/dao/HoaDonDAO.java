package hms.dao;

import hms.model.*;
import java.sql.*;

public class HoaDonDAO {
    public void luuHoaDon(HoaDon hd) throws SQLException {
        String sql = "INSERT INTO hoa_don (ma_hd, ma_luu_tru, ma_nv_lap, ngay_lap, tien_phong, tien_dich_vu, tien_den_bu, phu_phi, giam_gia_hang_khach, giam_gia_khuyen_mai, vat, tien_da_coc, tong_thanh_toan, da_thanh_toan, trang_thai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hd.getMaHD());
            ps.setString(2, hd.getMaLuuTru());
            ps.setString(3, hd.getMaNVLap());
            ps.setTimestamp(4, Timestamp.valueOf(hd.getNgayLap()));
            ps.setBigDecimal(5, hd.getTienPhong());
            ps.setBigDecimal(6, hd.getTienDichVu());
            ps.setBigDecimal(7, hd.getTienDenBu());
            ps.setBigDecimal(8, hd.getPhuPhi());
            ps.setBigDecimal(9, hd.getGiamGiaHangKhach());
            ps.setBigDecimal(10, hd.getGiamGiaKhuyenMai());
            ps.setBigDecimal(11, hd.getVat());
            ps.setBigDecimal(12, hd.getTienDaCoc());
            ps.setBigDecimal(13, hd.getTongThanhToan());
            ps.setBigDecimal(14, hd.getDaThanhToan());
            ps.setString(15, hd.getTrangThai().name());
            ps.executeUpdate();
        }
    }

    public void ghiThanhToan(String maHD, double soTien, HinhThucThanhToan hinhThuc, String maNV, TrangThaiHoaDon trangThaiMoi, double tongDaTra) throws SQLException {
        String sqlTT = "INSERT INTO thanh_toan (ma_hd, so_tien, hinh_thuc, ma_nv_thu) VALUES (?, ?, ?, ?)";
        String sqlHD = "UPDATE hoa_don SET da_thanh_toan = ?, trang_thai = ? WHERE ma_hd = ?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlTT)) {
                    ps.setString(1, maHD);
                    ps.setDouble(2, soTien);
                    ps.setString(3, hinhThuc.name());
                    ps.setString(4, maNV);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps2 = c.prepareStatement(sqlHD)) {
                    ps2.setDouble(1, tongDaTra);
                    ps2.setString(2, trangThaiMoi.name());
                    ps2.setString(3, maHD);
                    ps2.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }
}
