package hms.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Strategy Pattern (BR-17): Ưu tiên LE > CAO_DIEM/THAP_DIEM > CUOI_TUAN.
 */
public class GiaTheoMua implements ChinhSachGia {
    private final List<BangGia> danhSachBangGia;

    public GiaTheoMua(List<BangGia> danhSachBangGia) {
        this.danhSachBangGia = danhSachBangGia != null ? danhSachBangGia : Collections.emptyList();
    }

    @Override
    public double tinhGiaMotDem(LoaiPhong loaiPhong, LocalDate ngay) {
        BangGia apDung = null;
        for (BangGia bg : danhSachBangGia) {
            if (!bg.hieuLucCho(ngay, loaiPhong.getMa())) continue;
            if (bg.getLoaiBangGia() == LoaiBangGia.CUOI_TUAN) {
                DayOfWeek dow = ngay.getDayOfWeek();
                if (dow != DayOfWeek.FRIDAY && dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                    continue;
                }
            }
            if (apDung == null || bg.doUuTien() > apDung.doUuTien()) {
                apDung = bg;
            }
        }
        double heSo = (apDung != null) ? apDung.getHeSo() : 1.0;
        return loaiPhong.getGiaDem() * heSo;
    }
}
