package hms.service;

import hms.dao.ThietBiPhongDAO;
import hms.model.ThietBiPhong;
import hms.model.VaiTro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ThietBiService {
    private final ThietBiPhongDAO thietBiDAO = new ThietBiPhongDAO();

    public BigDecimal tinhTongDenBuTheoPhong(List<ThietBiPhong> danhSach, LocalDate ngayTinh) {
        if (danhSach == null || danhSach.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal tong = BigDecimal.ZERO;
        for (ThietBiPhong tb : danhSach) {
            if (tb != null) {
                tong = tong.add(tb.tinhTienDenBu(ngayTinh));
            }
        }
        return tong;
    }

    public BigDecimal tinhTongDenBuTuDB(String soPhong, LocalDate ngayTinh) throws SQLException {
        return tinhTongDenBuTheoPhong(thietBiDAO.layTheoPhong(soPhong), ngayTinh);
    }

    /**
     * BR-19: Miễn hoặc giảm tiền đền bù thiết bị — chỉ Quản lý hoặc Admin được duyệt.
     * @param tyLeMienGiam từ 0.0 (không giảm) đến 1.0 (miễn 100%).
     */
    public BigDecimal apDungMienGiamQuanLy(BigDecimal tienDenBuGoc, double tyLeMienGiam, VaiTro nguoiDuyet) throws NghiepVuException {
        if (tienDenBuGoc == null || tienDenBuGoc.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (tyLeMienGiam < 0.0 || tyLeMienGiam > 1.0) {
            throw new NghiepVuException("Tỷ lệ miễn/giảm đền bù phải nằm trong khoảng 0% - 100% (BR-19).");
        }
        if (tyLeMienGiam > 0.0 && nguoiDuyet != VaiTro.QUAN_LY && nguoiDuyet != VaiTro.ADMIN) {
            throw new NghiepVuException("Chỉ Quản lý hoặc Admin mới có quyền miễn/giảm tiền đền bù thiết bị (BR-19)!");
        }
        BigDecimal tyLeThu = BigDecimal.valueOf(1.0 - tyLeMienGiam);
        BigDecimal ketQua = tienDenBuGoc.multiply(tyLeThu).setScale(0, RoundingMode.HALF_UP);
        return ketQua.compareTo(BigDecimal.ZERO) > 0 ? ketQua : BigDecimal.ZERO;
    }
}
