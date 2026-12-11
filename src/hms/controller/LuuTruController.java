package hms.controller;

import hms.dao.LuuTruDAO;
import hms.model.*;
import hms.service.NghiepVuException;
import hms.service.QuanLyLuuTruService;
import java.sql.SQLException;
import java.util.List;

public class LuuTruController {
    private final QuanLyLuuTruService luuTruService = new QuanLyLuuTruService();
    private final LuuTruDAO luuTruDAO = new LuuTruDAO();

    public List<LuuTru> layDanhSachDangO() throws SQLException {
        return luuTruDAO.layDangO();
    }

    public LuuTru checkIn(PhieuDatPhong phieu, List<KhachOCung> khachOCungs, String soTheKhoa) throws NghiepVuException {
        return luuTruService.checkIn(phieu, khachOCungs, soTheKhoa);
    }

    public HoaDon checkOut(LuuTru lt, PhieuDatPhong phieu, KhachHang kh,
                           double tienDV, double tienDenBu, double phuPhi,
                           double tyLeKM, double soTienTra, HinhThucThanhToan hinhThuc) throws NghiepVuException {
        return luuTruService.checkOut(lt, phieu, kh, tienDV, tienDenBu, phuPhi, tyLeKM, soTienTra, hinhThuc);
    }
}
