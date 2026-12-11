package hms;

import hms.model.*;
import hms.service.QuanLyDatPhongService;
import hms.service.QuanLyLuuTruService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

public class BusinessRuleTest {
    public static void main(String[] args) {
        // 1. BR-03: Chồng lịch nửa mở
        LocalDate d1 = LocalDate.of(2026, 12, 10);
        LocalDate d2 = LocalDate.of(2026, 12, 12);
        LocalDate d3 = LocalDate.of(2026, 12, 14);
        assertFalse(QuanLyDatPhongService.biChongLich(d1, d2, d2, d3), "BR-03: [10,12) va [12,14) khong duoc chong");
        assertTrue(QuanLyDatPhongService.biChongLich(d1, d2, LocalDate.of(2026, 12, 11), d3), "BR-03: [10,12) va [11,14) phai chong");

        // 2. BR-17: GiaTheoMua ưu tiên LE > CAO_DIEM > CUOI_TUAN
        LoaiPhong lp = new LoaiPhong("DLX", "Deluxe", 3, 1_000_000, 200_000, "", false);
        BangGia bgCuoiTuan = new BangGia("BG1", "Cuoi tuan", LoaiBangGia.CUOI_TUAN, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, 1.2);
        BangGia bgLe = new BangGia("BG2", "Le", LoaiBangGia.LE, LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 26), null, 1.5);
        ChinhSachGia cs = new GiaTheoMua(Arrays.asList(bgCuoiTuan, bgLe));
        double giaLe = cs.tinhGiaMotDem(lp, LocalDate.of(2026, 12, 25)); // Thứ 6 vừa cuối tuần vừa lễ -> lấy 1.5
        assertEquals(1_500_000, giaLe, "BR-17: Uu tien LE (1.5x) hon CUOI_TUAN (1.2x)");

        // 3. BR-12: Hóa đơn giới hạn giảm tối đa 30% + VAT 10%
        HoaDon hd = new HoaDon();
        hd.setTienPhong(1_000_000);
        hd.setTienDaCoc(200_000);
        hd.tinhTong(0.15, 0.25); // 15% + 25% = 40% -> cap 30% -> còn 700k + 10% VAT = 770k - 200k cọc = 570k
        assertEquals(570_000, hd.getTongThanhToan().doubleValue(), "BR-12: Cap giam toi da 30%, VAT 10%, tru coc");

        // 4. BR-11: Phụ thu trả muộn
        LocalDateTime duKien = LocalDateTime.of(2026, 12, 12, 12, 0);
        assertEquals(0, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(45), 1_000_000), "BR-11: <= 1h khong phu thu");
        assertEquals(300_000, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusHours(2), 1_000_000), "BR-11: 1-3h phu thu 30%");
        assertEquals(1_000_000, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusHours(4), 1_000_000), "BR-11: >3h tinh them 1 dem");

        // 5. BR-16: Khóa tài khoản sau 5 lần sai
        TaiKhoan tk = new TaiKhoan("letan", "NV03", TaiKhoan.bamMatKhau("123456"), VaiTro.LE_TAN, false, 0);
        for (int i = 0; i < 5; i++) assertFalse(tk.dangNhap("wrong"), "BR-16: Sai mat khau");
        assertTrue(tk.isBiKhoa(), "BR-16: Phai khoa sau 5 lan sai");

        // 6. Factory + Đa hình
        NhanVien nv = NhanVienFactory.taoNhanVien(VaiTro.LE_TAN, "NV03", "Tung");
        assertTrue(nv instanceof LeTan, "Factory: Tao dung lop LeTan");
        assertTrue(nv.layChucNangDuocPhep().contains(ChucNang.DAT_PHONG), "Da hinh: LeTan co quyen DAT_PHONG");

        System.out.println("ALL 6 BUSINESS RULE & OOP PATTERN TESTS PASSED 100%!");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAIL: " + msg);
    }
    private static void assertFalse(boolean cond, String msg) {
        if (cond) throw new AssertionError("FAIL: " + msg);
    }
    private static void assertEquals(double expected, double actual, String msg) {
        if (Math.abs(expected - actual) > 0.01) {
            throw new AssertionError("FAIL: " + msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
