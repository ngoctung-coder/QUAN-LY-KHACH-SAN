package hms.model;

import java.time.LocalDate;

/**
 * Strategy Pattern (Mục 15): Chiến lược tính giá phòng theo từng đêm (BR-17).
 */
public interface ChinhSachGia {
    double tinhGiaMotDem(LoaiPhong loaiPhong, LocalDate ngay);

    default double tinhTongTien(LoaiPhong loaiPhong, LocalDate ngayNhan, LocalDate ngayTra) {
        double tong = 0;
        for (LocalDate d = ngayNhan; d.isBefore(ngayTra); d = d.plusDays(1)) {
            tong += tinhGiaMotDem(loaiPhong, d);
        }
        return tong;
    }
}
