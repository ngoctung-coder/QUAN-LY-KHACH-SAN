package hms.controller;

import hms.dao.*;
import hms.model.*;
import hms.service.NghiepVuException;
import hms.service.QuanLyDatPhongService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DatPhongController {
    private final QuanLyDatPhongService datPhongService = new QuanLyDatPhongService();
    private final PhieuDatPhongDAO phieuDAO = new PhieuDatPhongDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final PhongDAO phongDAO = new PhongDAO();

    public List<PhieuDatPhong> layDanhSachPhieu() throws SQLException {
        return phieuDAO.layTatCa();
    }

    public List<KhachHang> timKhachHang(String tuKhoa) throws SQLException {
        return khachHangDAO.timKiem(tuKhoa);
    }


    public List<String> timPhongBan(LocalDate nhan, LocalDate tra) throws SQLException {
        return phieuDAO.timPhongBiChongLich(nhan, tra);
    }

    public double tinhGiaPhong(String maLoai, LocalDate nhan, LocalDate tra) throws NghiepVuException {
        return datPhongService.tinhGiaPhong(maLoai, nhan, tra);
    }

    public PhieuDatPhong datPhong(KhachHang kh, List<ChiTietDatPhong> chiTiets,
                                  LocalDate ngayNhan, LocalDate ngayTra,
                                  KenhDat kenhDat, double tienCoc, HinhThucThanhToan hinhThuc,
                                  String yeuCau, boolean laDoan, String tenDoan) throws NghiepVuException {
        return datPhongService.taoPhieuDatPhong(kh, chiTiets, ngayNhan, ngayTra, kenhDat, tienCoc, hinhThuc, yeuCau, laDoan, tenDoan);
    }

    public void huyPhieu(PhieuDatPhong p, String lyDo) throws NghiepVuException {
        datPhongService.huyPhieu(p, lyDo);
    }
}
