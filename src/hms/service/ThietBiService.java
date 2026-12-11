package hms.service;

import hms.dao.ThietBiPhongDAO;
import hms.model.ThietBiPhong;

import java.math.BigDecimal;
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
}
