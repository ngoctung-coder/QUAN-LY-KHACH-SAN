package hms;

import hms.model.HoaDon;
import hms.model.ThietBiPhong;
import hms.model.TinhTrangThietBi;
import hms.service.ThietBiService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class HoaDonAndThietBiTest {

    private static void assertBigDecimalEquals(String expectedStr, BigDecimal actual, String msg) {
        BigDecimal expected = new BigDecimal(expectedStr);
        if (actual == null || expected.compareTo(actual) != 0) {
            throw new AssertionError("FAIL [" + msg + "]: expected=" + expected + ", actual=" + actual);
        }
    }

    public static void main(String[] args) {
        testHoaDonTinhTongCoBanVaCap30();
        testHoaDonCocLonHonTong();
        testThietBiHaoMonVaDenBu();
        testHoaDonApDungDenBuThietBi();
        System.out.println("ALL 4 HOADON & THIETBI TESTS PASSED 100%!");
    }

    private static void testHoaDonTinhTongCoBanVaCap30() {
        HoaDon hd = new HoaDon();
        hd.setTienPhong(new BigDecimal("1000000"));
        hd.setTienDichVu(new BigDecimal("200000"));
        hd.setTienDenBu(new BigDecimal("100000"));
        hd.setPhuPhi(new BigDecimal("0"));
        hd.setTienDaCoc(new BigDecimal("300000"));

        // Tổng trước giảm = 1.300.000; 20% + 15% = 35% -> cap 30% -> giảm 390.000 -> còn 910.000
        // VAT 10% = 91.000 -> tổng sau VAT = 1.001.000 -> trừ cọc 300.000 = 701.000
        hd.tinhTong(0.20, 0.15);
        assertBigDecimalEquals("701000", hd.getTongThanhToan(), "HoaDon tinhTong cap 30% + VAT 10% - coc");
    }

    private static void testHoaDonCocLonHonTong() {
        HoaDon hd = new HoaDon();
        hd.setTienPhong(new BigDecimal("500000"));
        hd.setTienDaCoc(new BigDecimal("800000"));
        hd.tinhTong(0.0, 0.0);
        assertBigDecimalEquals("0", hd.getTongThanhToan(), "HoaDon tongThanhToan khong am khi coc > tong");
    }

    private static void testThietBiHaoMonVaDenBu() {
        LocalDate ngayMua = LocalDate.of(2024, 1, 1);
        LocalDate ngayTinh = LocalDate.of(2026, 1, 1); // 731 ngày ~ 2 năm / 4 năm = 50%

        ThietBiPhong tv = new ThietBiPhong("TB01", "101", "Smart TV", new BigDecimal("10000000"), ngayMua, 4, TinhTrangThietBi.HONG);
        ThietBiPhong tuLanh = new ThietBiPhong("TB02", "101", "Tủ lạnh", new BigDecimal("6000000"), ngayMua, 5, TinhTrangThietBi.BINH_THUONG);

        BigDecimal denBuTV = tv.tinhTienDenBu(ngayTinh);
        if (denBuTV.compareTo(new BigDecimal("4900000")) < 0 || denBuTV.compareTo(new BigDecimal("5100000")) > 0) {
            throw new AssertionError("FAIL [Hao mon TV]: actual=" + denBuTV);
        }
        assertBigDecimalEquals("0", tuLanh.tinhTienDenBu(ngayTinh), "Thiet bi BINH_THUONG khong phai den bu");
    }

    private static void testHoaDonApDungDenBuThietBi() {
        LocalDate ngayTinh = LocalDate.of(2026, 1, 1);
        ThietBiPhong tb1 = new ThietBiPhong("TB01", "101", "Đèn ngủ", new BigDecimal("1000000"), ngayTinh, 5, TinhTrangThietBi.MAT);
        List<ThietBiPhong> ds = Arrays.asList(tb1);

        ThietBiService service = new ThietBiService();
        assertBigDecimalEquals("1000000", service.tinhTongDenBuTheoPhong(ds, ngayTinh), "ThietBiService tinh tong den bu");

        HoaDon hd = new HoaDon();
        hd.setTienPhong(new BigDecimal("1000000"));
        hd.apDungDenBuThietBi(ds, ngayTinh);
        hd.tinhTong(0.0, 0.0);
        // (1.000.000 + 1.000.000) * 1.1 = 2.200.000
        assertBigDecimalEquals("2200000", hd.getTongThanhToan(), "HoaDon tich hop apDungDenBuThietBi");
    }
}
