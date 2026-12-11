package hms.model;

import java.time.LocalDate;

public class GiaTheoDem implements ChinhSachGia {
    @Override
    public double tinhGiaMotDem(LoaiPhong loaiPhong, LocalDate ngay) {
        return loaiPhong.getGiaDem();
    }
}
