package hms;

import hms.model.HoaDon;
import hms.model.ThietBiPhong;
import hms.model.TinhTrangThietBi;
import hms.service.QuanLyLuuTruService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class HoaDonAndThietBiEdgeTest {

    private static void assertBigDecimalEquals(String expectedStr, BigDecimal actual, String msg) {
        BigDecimal expected = new BigDecimal(expectedStr);
        if (actual == null || expected.compareTo(actual) != 0) {
            throw new AssertionError("FAIL [" + msg + "]: expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertDoubleEquals(double expected, double actual, String msg) {
        if (Math.abs(expected - actual) > 0.01) {
            throw new AssertionError("FAIL [" + msg + "]: expected=" + expected + ", actual=" + actual);
        }
    }

    public static void main(String[] args) {
        testThietBiMoiMua0Ngay();
        testThietBiVuotQuaTuoiTho();
        testThietBiNgayMuaTuongLai();
        testThietBiGiaMuaAm();
        testHoaDonGiaTriAmVaTongBangKhong();
        testPhuThuTraMuonCacMocBien();
        System.out.println("ALL HOADON & THIETBI EDGE TESTS PASSED 100%!");
    }

    private static void testThietBiMoiMua0Ngay() {
        LocalDate ngay = LocalDate.of(2026, 5, 1);
        ThietBiPhong tbHong = new ThietBiPhong("TB01", "101", "Smart TV", new BigDecimal("10000000"), ngay, 5, TinhTrangThietBi.HONG);
        ThietBiPhong tbBinhThuong = new ThietBiPhong("TB02", "101", "Tủ lạnh", new BigDecimal("6000000"), ngay, 5, TinhTrangThietBi.BINH_THUONG);

        assertBigDecimalEquals("10000000", tbHong.tinhGiaTriConLai(ngay), "Moi mua 0 ngay: giaTriConLai == giaMuaMoi");
        assertBigDecimalEquals("10000000", tbHong.tinhTienDenBu(ngay), "Moi mua 0 ngay (HONG): tienDenBu == giaMuaMoi");
        assertBigDecimalEquals("0", tbBinhThuong.tinhTienDenBu(ngay), "Moi mua 0 ngay (BINH_THUONG): tienDenBu == 0");
    }

    private static void testThietBiVuotQuaTuoiTho() {
        LocalDate ngayMua = LocalDate.of(2020, 1, 1);
        LocalDate ngayTinh = LocalDate.of(2026, 1, 1); // 6 nam > tuoiThoNam 4
        ThietBiPhong tb = new ThietBiPhong("TB03", "102", "Máy lạnh", new BigDecimal("12000000"), ngayMua, 4, TinhTrangThietBi.MAT);

        assertBigDecimalEquals("0", tb.tinhGiaTriConLai(ngayTinh), "Vuot qua tuoi tho: giaTriConLai == 0");
        assertBigDecimalEquals("0", tb.tinhTienDenBu(ngayTinh), "Vuot qua tuoi tho (MAT): tienDenBu == 0");
    }

    private static void testThietBiNgayMuaTuongLai() {
        LocalDate ngayTinh = LocalDate.of(2026, 5, 1);
        LocalDate ngayMuaTuongLai = LocalDate.of(2027, 1, 1);
        ThietBiPhong tb = new ThietBiPhong("TB04", "103", "Đèn chùm", new BigDecimal("8000000"), ngayMuaTuongLai, 5, TinhTrangThietBi.HONG);

        assertBigDecimalEquals("8000000", tb.tinhGiaTriConLai(ngayTinh), "Ngay mua o tuong lai: khong am, bang gia mua");
        assertBigDecimalEquals("8000000", tb.tinhTienDenBu(ngayTinh), "Ngay mua o tuong lai (HONG): tienDenBu == gia mua");
    }

    private static void testThietBiGiaMuaAm() {
        LocalDate ngay = LocalDate.of(2026, 5, 1);
        ThietBiPhong tb = new ThietBiPhong("TB05", "104", "Ấm siêu tốc", new BigDecimal("-500000"), ngay, 3, TinhTrangThietBi.MAT);

        assertBigDecimalEquals("0", tb.tinhGiaTriConLai(ngay), "giaMuaMoi < 0: giaTriConLai == 0");
        assertBigDecimalEquals("0", tb.tinhTienDenBu(ngay), "giaMuaMoi < 0 (MAT): tienDenBu == 0");
    }

    private static void testHoaDonGiaTriAmVaTongBangKhong() {
        // Truyen ty le giam gia am -> duoc kep ve 0
        HoaDon hdGiamAm = new HoaDon();
        hdGiamAm.setTienPhong(new BigDecimal("1000000"));
        hdGiamAm.tinhTong(-0.15, -0.20);
        assertBigDecimalEquals("0", hdGiamAm.getGiamGiaHangKhach(), "Ty le giam hang am -> kep ve 0");
        assertBigDecimalEquals("0", hdGiamAm.getGiamGiaKhuyenMai(), "Ty le giam KM am -> kep ve 0");
        assertBigDecimalEquals("100000", hdGiamAm.getVat(), "VAT 10% tren 1.000.000");
        assertBigDecimalEquals("1100000", hdGiamAm.getTongThanhToan(), "Tong thanh toan khi giam gia am kep ve 0");

        // Truyen so tien am -> tong duoc kep ve 0
        HoaDon hdTienAm = new HoaDon();
        hdTienAm.setTienPhong(new BigDecimal("-500000"));
        hdTienAm.setTienDichVu(new BigDecimal("-100000"));
        hdTienAm.tinhTong(-0.10, -0.05);
        assertBigDecimalEquals("0", hdTienAm.getVat(), "Tien am -> sauGiam kep ve 0 -> VAT == 0");
        assertBigDecimalEquals("0", hdTienAm.getTongThanhToan(), "Tien am -> tongThanhToan kep ve 0");

        // Tong bang 0
        HoaDon hdZero = new HoaDon();
        hdZero.setTienPhong(BigDecimal.ZERO);
        hdZero.setTienDichVu(BigDecimal.ZERO);
        hdZero.setTienDenBu(BigDecimal.ZERO);
        hdZero.setPhuPhi(BigDecimal.ZERO);
        hdZero.setTienDaCoc(BigDecimal.ZERO);
        hdZero.tinhTong(0.10, 0.05);
        assertBigDecimalEquals("0", hdZero.getGiamGiaHangKhach(), "Tong 0 -> giamGiaHangKhach == 0");
        assertBigDecimalEquals("0", hdZero.getGiamGiaKhuyenMai(), "Tong 0 -> giamGiaKhuyenMai == 0");
        assertBigDecimalEquals("0", hdZero.getVat(), "Tong 0 -> VAT == 0");
        assertBigDecimalEquals("0", hdZero.getTongThanhToan(), "Tong 0 -> tongThanhToan == 0");
    }

    private static void testPhuThuTraMuonCacMocBien() {
        LocalDateTime duKien = LocalDateTime.of(2026, 12, 12, 12, 0);
        double giaMotDem = 1_000_000;

        assertDoubleEquals(0, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(0), giaMotDem), "Tra muon 0 phut -> 0");
        assertDoubleEquals(0, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(60), giaMotDem), "Tra muon 60 phut -> 0");
        assertDoubleEquals(300_000, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(61), giaMotDem), "Tra muon 61 phut -> 30% gia dem");
        assertDoubleEquals(300_000, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(180), giaMotDem), "Tra muon 180 phut -> 30% gia dem");
        assertDoubleEquals(1_000_000, QuanLyLuuTruService.tinhPhuThuTraMuon(duKien, duKien.plusMinutes(181), giaMotDem), "Tra muon 181 phut -> 100% gia dem");
    }
}
