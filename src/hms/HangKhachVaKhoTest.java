package hms;

import hms.model.HangKhach;
import hms.model.VatTuKho;

public class HangKhachVaKhoTest {

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("FAIL [" + msg + "]: expected=" + expected + ", actual=" + actual);
        }
    }

    public static void main(String[] args) {
        testHangKhachBienChiTieu();
        testVatTuKhoTrangThaiBien();
        System.out.println("ALL HANGKHACH & VATTUKHO BOUNDARY TESTS PASSED 100%!");
    }

    private static void testHangKhachBienChiTieu() {
        assertEquals(HangKhach.THUONG, HangKhach.xacDinhHangTheoChiTieu(0), "Chi tieu 0 -> THUONG");
        assertEquals(HangKhach.THUONG, HangKhach.xacDinhHangTheoChiTieu(4_999_999), "Chi tieu 4_999_999 -> THUONG");
        assertEquals(HangKhach.BAC, HangKhach.xacDinhHangTheoChiTieu(5_000_000), "Chi tieu 5_000_000 -> BAC");
        assertEquals(HangKhach.BAC, HangKhach.xacDinhHangTheoChiTieu(14_999_999), "Chi tieu 14_999_999 -> BAC");
        assertEquals(HangKhach.VANG, HangKhach.xacDinhHangTheoChiTieu(15_000_000), "Chi tieu 15_000_000 -> VANG");
        assertEquals(HangKhach.VANG, HangKhach.xacDinhHangTheoChiTieu(29_999_999), "Chi tieu 29_999_999 -> VANG");
        assertEquals(HangKhach.VIP, HangKhach.xacDinhHangTheoChiTieu(30_000_000), "Chi tieu 30_000_000 -> VIP");
    }

    private static void testVatTuKhoTrangThaiBien() {
        VatTuKho duoiMuc = new VatTuKho("VT01", "Khăn tắm", "Cái", 9, 10);
        assertEquals("Dưới mức tối thiểu", duoiMuc.getTrangThai(), "tonKho < mucToiThieu -> Dưới mức tối thiểu");

        VatTuKho bangMuc = new VatTuKho("VT02", "Bàn chải", "Cái", 10, 10);
        assertEquals("Đủ tồn", bangMuc.getTrangThai(), "tonKho == mucToiThieu -> Đủ tồn");

        VatTuKho trenMuc = new VatTuKho("VT03", "Nước suối", "Chai", 11, 10);
        assertEquals("Đủ tồn", trenMuc.getTrangThai(), "tonKho > mucToiThieu -> Đủ tồn");
    }
}
