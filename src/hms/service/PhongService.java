package hms.service;

import hms.dao.PhongDAO;
import hms.model.Phong;
import hms.model.TrangThaiPhong;
import hms.model.VaiTro;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Quy tắc chuyển trạng thái phòng theo bảng 4.2 của đặc tả v4 (BR-08).
 * Chỉ chứa các chuyển do người dùng thao tác trên sơ đồ phòng (UC-03).
 * Các chuyển do hệ thống hoặc use case khác (TRONG→DA_DAT, DA_DAT→DANG_SU_DUNG,
 * DANG_SU_DUNG→DANG_DON_DEP, DA_DAT→TRONG) không đi qua đây.
 */
public class PhongService {

    private static final Map<TrangThaiPhong, Set<TrangThaiPhong>> CHUYEN_TAY = Map.of(
            TrangThaiPhong.TRONG, EnumSet.of(TrangThaiPhong.BAO_TRI),
            TrangThaiPhong.DA_DAT, EnumSet.of(TrangThaiPhong.TRONG),
            TrangThaiPhong.DANG_DON_DEP, EnumSet.of(TrangThaiPhong.TRONG, TrangThaiPhong.BAO_TRI),
            TrangThaiPhong.BAO_TRI, EnumSet.of(TrangThaiPhong.TRONG));

    private final PhongDAO dao = new PhongDAO();

    public List<Phong> danhSach(TrangThaiPhong loc) {
        return dao.timTatCa(loc);
    }

    /** Các trạng thái đích mà vai trò này được phép chuyển tới từ trạng thái hiện tại. */
    public List<TrangThaiPhong> chuyenHopLe(TrangThaiPhong tu, VaiTro vaiTro) {
        List<TrangThaiPhong> ds = new ArrayList<>();
        for (TrangThaiPhong den : CHUYEN_TAY.getOrDefault(tu, Set.of())) {
            if (coQuyen(vaiTro, tu, den)) ds.add(den);
        }
        return ds;
    }

    public void doiTrangThai(String soPhong, TrangThaiPhong moi, String ghiChu, VaiTro vaiTro)
            throws NghiepVuException {
        Phong hienTai = dao.timTheoSo(soPhong);
        if (hienTai == null) {
            throw new NghiepVuException("Không tìm thấy phòng " + soPhong + ".");
        }
        TrangThaiPhong tu = hienTai.getTrangThai();

        if (!CHUYEN_TAY.getOrDefault(tu, Set.of()).contains(moi)) {
            throw new NghiepVuException("Không thể chuyển từ " + tu.getTen() + " sang " + moi.getTen() + ".");
        }
        if (!coQuyen(vaiTro, tu, moi)) {
            throw new NghiepVuException(vaiTro.getTen() + " không được thực hiện chuyển này.");
        }
        if (moi == TrangThaiPhong.BAO_TRI && (ghiChu == null || ghiChu.isBlank())) {
            throw new NghiepVuException("Bắt buộc nhập ghi chú khi đưa phòng vào bảo trì.");
        }
        if (!dao.capNhatTrangThai(soPhong, tu, moi, vaiTro, ghiChu)) {
            throw new NghiepVuException("Trạng thái phòng vừa thay đổi. Vui lòng làm mới và thử lại.");
        }
    }

    private boolean coQuyen(VaiTro vaiTro, TrangThaiPhong tu, TrangThaiPhong den) {
        // UC-03: nhân viên buồng phòng chỉ dọn xong (DANG_DON_DEP→TRONG) hoặc báo sự cố (→BAO_TRI)
        if (vaiTro == VaiTro.BUONG_PHONG) {
            return tu == TrangThaiPhong.DANG_DON_DEP
                    && (den == TrangThaiPhong.TRONG || den == TrangThaiPhong.BAO_TRI);
        }
        return true;
    }
}
